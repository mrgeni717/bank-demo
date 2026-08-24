package com.bankdemo.account;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountService {

    private static final int MAX_ACCOUNT_NUMBER_ATTEMPTS = 5;

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public Account createAccount(Long customerId, AccountType accountType, String currency) {
        String accountNumber = generateUniqueAccountNumber();
        Account account = new Account(customerId, accountNumber, accountType, currency);
        return accountRepository.save(account);
    }

    public List<Account> findByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }

    public Account findByIdOwnedBy(Long accountId, Long customerId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        if (!account.getCustomerId().equals(customerId)) {
            // Deliberately the same exception as "not found" rather than a
            // 403 - avoids confirming to a caller that an account ID exists
            // but belongs to someone else.
            throw new AccountNotFoundException(accountId);
        }
        return account;
    }

    private String generateUniqueAccountNumber() {
        for (int attempt = 0; attempt < MAX_ACCOUNT_NUMBER_ATTEMPTS; attempt++) {
            String candidate = IbanGenerator.generate();
            if (accountRepository.findByAccountNumber(candidate).isEmpty()) {
                return candidate;
            }
        }
        throw new IllegalStateException("Could not generate a unique account number after "
                + MAX_ACCOUNT_NUMBER_ATTEMPTS + " attempts");
    }
}
