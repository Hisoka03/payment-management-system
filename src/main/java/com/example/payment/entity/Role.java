package com.example.payment.entity;

public enum Role {
    ADMIN("Administrator", "bg-dark-subtle text-dark-emphasis"),
    PAYMENT_MANAGER("Payment Manager", "bg-primary-subtle text-primary-emphasis"),
    USER("Standard User", "bg-info-subtle text-info-emphasis");

    private final String label;
    private final String badgeClass;

    Role(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
