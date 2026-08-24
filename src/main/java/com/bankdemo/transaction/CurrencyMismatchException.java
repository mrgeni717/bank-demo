package com.bankdemo.transaction;

public class CurrencyMismatchException extends RuntimeException {

    public CurrencyMismatchException(String fromCurrency, String toCurrency) {
        super("Cannot transfer between accounts with different currencies ("
                + fromCurrency + " -> " + toCurrency + "); currency conversion is not supported in v1");
    }
}
