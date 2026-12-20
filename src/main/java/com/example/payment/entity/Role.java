package com.example.payment.entity;

public enum Role {
    ADMIN("Administrator"),
    PAYMENT_MANAGER("Payment Manager"),
    USER("Standard User");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
