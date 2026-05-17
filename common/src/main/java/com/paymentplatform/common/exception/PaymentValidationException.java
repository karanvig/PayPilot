package com.paymentplatform.common.exception;

public class PaymentValidationException extends PaymentPlatformException {
    public PaymentValidationException(String message) {
        super(message, "VALIDATION_ERROR");
    }

    public PaymentValidationException(String message, String details) {
        super(message, "VALIDATION_ERROR", details);
    }
}
