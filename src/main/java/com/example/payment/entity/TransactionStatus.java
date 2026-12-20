package com.example.payment.entity;

public enum TransactionStatus {
    PENDING("Pending", "warning", "#ffc107", "bi-hourglass-split"),
    SUCCESSFUL("Successful", "success", "#198754", "bi-check2-circle"),
    FAILED("Failed", "danger", "#dc3545", "bi-x-circle"),
    CANCELLED("Cancelled", "secondary", "#6c757d", "bi-slash-circle");

    private final String label;
    private final String color;
    private final String hexColor;
    private final String icon;

    TransactionStatus(String label, String color, String hexColor, String icon) {
        this.label = label;
        this.color = color;
        this.hexColor = hexColor;
        this.icon = icon;
    }

    // Bootstrap Icons class
    public String getIcon() {
        return icon;
    }

    public String getLabel() {
        return label;
    }

    // Bootstrap color name (warning, success, ...)
    public String getColor() {
        return color;
    }

    // used by the donut chart of the dashboard
    public String getHexColor() {
        return hexColor;
    }

    public String getBadgeClass() {
        return "bg-" + color + "-subtle text-" + color + "-emphasis";
    }

    // Successful, Failed and Cancelled cannot be changed anymore
    public boolean isFinalStatus() {
        return this != PENDING;
    }
}
