package com.example.payment.dto;

import com.example.payment.entity.TransactionStatus;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Filter of the dashboard and of the CSV report.
 */
public class StatsFilter {

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fromDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate toDate;

    private TransactionStatus status;

    public TransactionFilter toTransactionFilter() {
        TransactionFilter filter = new TransactionFilter();
        filter.setFromDate(fromDate);
        filter.setToDate(toDate);
        filter.setStatus(status);
        return filter;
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

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }
}
