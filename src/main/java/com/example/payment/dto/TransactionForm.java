package com.example.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Data typed in the "new transaction" and "edit transaction" forms.
 */
public class TransactionForm {

    @NotNull(message = "The amount is required")
    @DecimalMin(value = "0.01", message = "The amount must be greater than zero")
    @Digits(integer = 13, fraction = 2, message = "Maximum 2 decimals")
    private BigDecimal amount;

    @NotBlank(message = "Please choose a payment method")
    private String paymentMethod;

    @NotBlank(message = "The payer is required")
    @Size(max = 100, message = "Maximum 100 characters")
    private String payer;

    @NotBlank(message = "The beneficiary is required")
    @Size(max = 100, message = "Maximum 100 characters")
    private String beneficiary;

    @NotNull(message = "The date is required")
    @PastOrPresent(message = "The date cannot be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate transactionDate;

    @Size(max = 255, message = "Maximum 255 characters")
    private String description;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPayer() {
        return payer;
    }

    public void setPayer(String payer) {
        this.payer = payer;
    }

    public String getBeneficiary() {
        return beneficiary;
    }

    public void setBeneficiary(String beneficiary) {
        this.beneficiary = beneficiary;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
