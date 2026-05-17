package com.paymentplatform.payment.mapper;

import com.paymentplatform.payment.entity.Payment;
import com.paymentplatform.payment.dto.PaymentResponse;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {
    
    public PaymentResponse toResponse(Payment payment) {
        if (payment == null) {
            return null;
        }
        
        return PaymentResponse.builder()
                .id(payment.getId())
                .transactionId(payment.getTransactionId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .description(payment.getDescription())
                .customerId(payment.getCustomerId())
                .merchantId(payment.getMerchantId())
                .retryCount(payment.getRetryCount())
                .lastErrorMessage(payment.getLastErrorMessage())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .completedAt(payment.getCompletedAt())
                .build();
    }
}
