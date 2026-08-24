package com.bankdemo.account;

import com.bankdemo.security.AuthenticatedCustomer;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;
    private final AuthenticatedCustomer authenticatedCustomer;

    public AccountController(AccountService accountService, AuthenticatedCustomer authenticatedCustomer) {
        this.accountService = accountService;
        this.authenticatedCustomer = authenticatedCustomer;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        Long customerId = authenticatedCustomer.currentCustomerId();
        Account account = accountService.createAccount(customerId, request.accountType(), request.currencyOrDefault());
        return ResponseEntity.ok(AccountResponse.from(account));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> listMyAccounts() {
        Long customerId = authenticatedCustomer.currentCustomerId();
        List<AccountResponse> accounts = accountService.findByCustomerId(customerId).stream()
                .map(AccountResponse::from)
                .toList();
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable Long id) {
        Long customerId = authenticatedCustomer.currentCustomerId();
        Account account = accountService.findByIdOwnedBy(id, customerId);
        return ResponseEntity.ok(AccountResponse.from(account));
    }
}
