package com.paymentplatform.payment.dto;

import com.paymentplatform.common.enums.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePaymentStatusRequest {
    
    @NotNull(message = "Status is required")
    private PaymentStatus status;
    
    private String errorMessage;
}
