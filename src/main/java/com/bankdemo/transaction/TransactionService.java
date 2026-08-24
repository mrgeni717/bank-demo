package com.bankdemo.transaction;

import com.bankdemo.account.Account;
import com.bankdemo.account.AccountNotFoundException;
import com.bankdemo.account.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Core ledger logic. Every balance change happens inside a single DB
 * transaction that also writes the corresponding BankTransaction row, with
 * a pessimistic row lock on every account involved - so two concurrent
 * operations touching the same account can never race each other's
 * balance read-modify-write.
 *
 * Failures (e.g. insufficient funds) simply throw and let the whole
 * database transaction roll back - no partial ledger entry is written for
 * a failed attempt. This keeps the ledger honest: every persisted
 * BankTransaction row represents money that actually moved.
 */
@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public BankTransaction deposit(Long customerId, Long accountId, BigDecimal amount) {
        Account account = lockOwnedAccount(accountId, customerId);

        account.credit(amount);
        accountRepository.save(account);

        BankTransaction txn = new BankTransaction(
                generateReference(), TransactionType.DEPOSIT, null, account.getId(), amount, account.getCurrency());
        txn.markCompleted();
        return transactionRepository.save(txn);
    }

    @Transactional
    public BankTransaction withdraw(Long customerId, Long accountId, BigDecimal amount) {
        Account account = lockOwnedAccount(accountId, customerId);

        account.debit(amount); // throws InsufficientFundsException -> rolls back, no ledger row written

        accountRepository.save(account);

        BankTransaction txn = new BankTransaction(
                generateReference(), TransactionType.WITHDRAWAL, account.getId(), null, amount, account.getCurrency());
        txn.markCompleted();
        return transactionRepository.save(txn);
    }

    @Transactional
    public BankTransaction transfer(Long customerId, Long fromAccountId, Long toAccountId, BigDecimal amount) {
        if (fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        // Lock accounts in a consistent order (ascending ID) regardless of
        // transfer direction, so two concurrent transfers between the same
        // pair of accounts can never deadlock waiting on each other's locks.
        Long firstId = Math.min(fromAccountId, toAccountId);
        Long secondId = Math.max(fromAccountId, toAccountId);

        Account first = accountRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new AccountNotFoundException(firstId));
        Account second = accountRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new AccountNotFoundException(secondId));

        Account fromAccount = fromAccountId.equals(firstId) ? first : second;
        Account toAccount = toAccountId.equals(firstId) ? first : second;

        // Only the source account must belong to the authenticated customer -
        // you can send money to any valid account in the bank, same as a
        // real transfer, but you can only send it *from* your own account.
        if (!fromAccount.getCustomerId().equals(customerId)) {
            throw new AccountNotFoundException(fromAccountId);
        }

        if (!fromAccount.getCurrency().equals(toAccount.getCurrency())) {
            throw new CurrencyMismatchException(fromAccount.getCurrency(), toAccount.getCurrency());
        }

        fromAccount.debit(amount); // throws InsufficientFundsException -> rolls back
        toAccount.credit(amount);

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        BankTransaction txn = new BankTransaction(
                generateReference(), TransactionType.TRANSFER,
                fromAccount.getId(), toAccount.getId(), amount, fromAccount.getCurrency());
        txn.markCompleted();
        return transactionRepository.save(txn);
    }

    public List<BankTransaction> history(Long accountId) {
        return transactionRepository.findByFromAccountIdOrToAccountIdOrderByCreatedAtDesc(accountId, accountId);
    }

    private Account lockOwnedAccount(Long accountId, Long customerId) {
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        if (!account.getCustomerId().equals(customerId)) {
            throw new AccountNotFoundException(accountId);
        }
        return account;
    }

    private String generateReference() {
        return UUID.randomUUID().toString();
    }
}
