package com.example.payment.entity;

public enum TransactionStatus {
    PENDING("Pending", "bg-warning text-dark"),
    SUCCESSFUL("Successful", "bg-success"),
    FAILED("Failed", "bg-danger"),
    CANCELLED("Cancelled", "bg-secondary");

    private final String label;
    private final String badgeClass;

    TransactionStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    // Successful, Failed and Cancelled cannot be changed anymore
    public boolean isFinalStatus() {
        return this != PENDING;
    }
}
