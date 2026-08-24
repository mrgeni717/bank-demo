package com.bankdemo.account;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateAccountRequest(

        @NotNull(message = "Account type is required")
        AccountType accountType,

        @Pattern(regexp = "[A-Z]{3}", message = "Currency must be a 3-letter ISO code")
        String currency
) {
    public String currencyOrDefault() {
        return (currency == null || currency.isBlank()) ? "EUR" : currency;
    }
}
