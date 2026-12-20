package com.example.payment.dto;

import com.example.payment.entity.TransactionStatus;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Numbers shown on the dashboard.
 */
public class DashboardStats {

    private long totalCount;
    private BigDecimal totalAmount = BigDecimal.ZERO;
    private BigDecimal successfulAmount = BigDecimal.ZERO;
    private long successfulCount;
    private long failedCount;
    private long pendingCount;
    private long cancelledCount;
    private List<StatusLine> statusLines = new ArrayList<>();
    private List<MonthLine> monthLines = new ArrayList<>();
    private String donutGradient = "#e5e7eb";

    public long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(long totalCount) {
        this.totalCount = totalCount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getSuccessfulAmount() {
        return successfulAmount;
    }

    public void setSuccessfulAmount(BigDecimal successfulAmount) {
        this.successfulAmount = successfulAmount;
    }

    public long getSuccessfulCount() {
        return successfulCount;
    }

    public void setSuccessfulCount(long successfulCount) {
        this.successfulCount = successfulCount;
    }

    public long getFailedCount() {
        return failedCount;
    }

    public void setFailedCount(long failedCount) {
        this.failedCount = failedCount;
    }

    public long getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(long pendingCount) {
        this.pendingCount = pendingCount;
    }

    public long getCancelledCount() {
        return cancelledCount;
    }

    public void setCancelledCount(long cancelledCount) {
        this.cancelledCount = cancelledCount;
    }

    public List<StatusLine> getStatusLines() {
        return statusLines;
    }

    public void setStatusLines(List<StatusLine> statusLines) {
        this.statusLines = statusLines;
    }

    public List<MonthLine> getMonthLines() {
        return monthLines;
    }

    public void setMonthLines(List<MonthLine> monthLines) {
        this.monthLines = monthLines;
    }

    public String getDonutGradient() {
        return donutGradient;
    }

    public void setDonutGradient(String donutGradient) {
        this.donutGradient = donutGradient;
    }

    // percentage of successful transactions
    public double getSuccessRate() {
        return totalCount == 0 ? 0 : successfulCount * 100.0 / totalCount;
    }

    /** One line of the "by status" table. */
    public static class StatusLine {
        private final TransactionStatus status;
        private final long count;
        private final BigDecimal amount;
        private final double percent;

        public StatusLine(TransactionStatus status, long count, BigDecimal amount, double percent) {
            this.status = status;
            this.count = count;
            this.amount = amount;
            this.percent = percent;
        }

        public TransactionStatus getStatus() {
            return status;
        }

        public long getCount() {
            return count;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public double getPercent() {
            return percent;
        }
    }

    /** One line of the "by month" table. */
    public static class MonthLine {
        private final String month;
        private final String shortMonth;
        private long count;
        private BigDecimal amount = BigDecimal.ZERO;
        private BigDecimal successfulAmount = BigDecimal.ZERO;
        private double heightPercent;

        public MonthLine(String month, String shortMonth) {
            this.month = month;
            this.shortMonth = shortMonth;
        }

        public void add(BigDecimal value, boolean successful) {
            count++;
            amount = amount.add(value);
            if (successful) {
                successfulAmount = successfulAmount.add(value);
            }
        }

        public String getMonth() {
            return month;
        }

        public long getCount() {
            return count;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public BigDecimal getSuccessfulAmount() {
            return successfulAmount;
        }

        public String getShortMonth() {
            return shortMonth;
        }

        // height of the bar in the chart (the biggest month = 100)
        public double getHeightPercent() {
            return heightPercent;
        }

        public void setHeightPercent(double heightPercent) {
            this.heightPercent = heightPercent;
        }
    }
}
