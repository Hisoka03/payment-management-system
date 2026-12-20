package com.example.payment.dto;

import com.example.payment.entity.TransactionStatus;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/**
 * Search criteria of the transactions page. Empty fields are ignored.
 */
public class TransactionFilter {

    private String reference;
    private String keyword;
    private TransactionStatus status;
    private String paymentMethod;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fromDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate toDate;

    private BigDecimal minAmount;
    private BigDecimal maxAmount;

    private int page = 0;

    // used to keep the filters in the pagination links
    public String toQueryString() {
        StringBuilder sb = new StringBuilder();
        append(sb, "reference", reference);
        append(sb, "keyword", keyword);
        append(sb, "status", status == null ? null : status.name());
        append(sb, "paymentMethod", paymentMethod);
        append(sb, "fromDate", fromDate == null ? null : fromDate.toString());
        append(sb, "toDate", toDate == null ? null : toDate.toString());
        append(sb, "minAmount", minAmount == null ? null : minAmount.toPlainString());
        append(sb, "maxAmount", maxAmount == null ? null : maxAmount.toPlainString());
        return sb.toString();
    }

    private void append(StringBuilder sb, String name, String value) {
        if (value != null && !value.isBlank()) {
            sb.append('&').append(name).append('=').append(URLEncoder.encode(value, StandardCharsets.UTF_8));
        }
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public void setToDate(LocalDate toDate) {
        this.toDate = toDate;
    }

    public BigDecimal getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(BigDecimal minAmount) {
        this.minAmount = minAmount;
    }

    public BigDecimal getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(BigDecimal maxAmount) {
        this.maxAmount = maxAmount;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }
}
