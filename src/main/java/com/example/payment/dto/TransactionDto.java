package com.example.payment.dto;

import com.example.payment.entity.PaymentTransaction;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * What the REST API returns for a transaction (we do not return the entity directly).
 */
public record TransactionDto(
        Long id,
        String reference,
        BigDecimal amount,
        String currency,
        String paymentMethod,
        String payer,
        String beneficiary,
        LocalDate transactionDate,
        String status,
        String createdBy) {

    public static TransactionDto from(PaymentTransaction t) {
        return new TransactionDto(
                t.getId(),
                t.getReference(),
                t.getAmount(),
                t.getCurrency(),
                t.getPaymentMethod(),
                t.getPayer(),
                t.getBeneficiary(),
                t.getTransactionDate(),
                t.getStatus().name(),
                t.getCreatedBy().getUsername());
    }
}
