package com.paymentplatform.common.enums;

public enum PaymentStatus {
    CREATED("Payment created"),
    PROCESSING("Payment is being processed"),
    SUCCESS("Payment completed successfully"),
    FAILED("Payment failed"),
    RETRYING("Payment is being retried");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
