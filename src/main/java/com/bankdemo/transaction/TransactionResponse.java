package com.bankdemo.transaction;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id,
        String reference,
        TransactionType type,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        String currency,
        TransactionStatus status,
        Instant createdAt,
        Instant completedAt
) {
    public static TransactionResponse from(BankTransaction txn) {
        return new TransactionResponse(
                txn.getId(),
                txn.getReference(),
                txn.getType(),
                txn.getFromAccountId(),
                txn.getToAccountId(),
                txn.getAmount(),
                txn.getCurrency(),
                txn.getStatus(),
                txn.getCreatedAt(),
                txn.getCompletedAt()
        );
    }
}
