package com.bankdemo.transaction;

import com.bankdemo.account.AccountService;
import com.bankdemo.security.AuthenticatedCustomer;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final AccountService accountService;
    private final AuthenticatedCustomer authenticatedCustomer;

    public TransactionController(TransactionService transactionService,
                                  AccountService accountService,
                                  AuthenticatedCustomer authenticatedCustomer) {
        this.transactionService = transactionService;
        this.accountService = accountService;
        this.authenticatedCustomer = authenticatedCustomer;
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(@Valid @RequestBody DepositRequest request) {
        Long customerId = authenticatedCustomer.currentCustomerId();
        BankTransaction txn = transactionService.deposit(customerId, request.accountId(), request.amount());
        return ResponseEntity.ok(TransactionResponse.from(txn));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(@Valid @RequestBody WithdrawalRequest request) {
        Long customerId = authenticatedCustomer.currentCustomerId();
        BankTransaction txn = transactionService.withdraw(customerId, request.accountId(), request.amount());
        return ResponseEntity.ok(TransactionResponse.from(txn));
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request) {
        Long customerId = authenticatedCustomer.currentCustomerId();
        BankTransaction txn = transactionService.transfer(
                customerId, request.fromAccountId(), request.toAccountId(), request.amount());
        return ResponseEntity.ok(TransactionResponse.from(txn));
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransactionResponse>> history(@PathVariable Long accountId) {
        Long customerId = authenticatedCustomer.currentCustomerId();
        // Verifies the account exists AND belongs to the caller (404s otherwise)
        // before returning any transaction history for it.
        accountService.findByIdOwnedBy(accountId, customerId);

        List<TransactionResponse> transactions = transactionService.history(accountId).stream()
                .map(TransactionResponse::from)
                .toList();
        return ResponseEntity.ok(transactions);
    }
}
