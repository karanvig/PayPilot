package com.paymentplatform.payment.service;

import com.paymentplatform.common.enums.PaymentStatus;
import com.paymentplatform.payment.dto.CreatePaymentRequest;
import com.paymentplatform.payment.dto.PaymentResponse;
import com.paymentplatform.payment.entity.IdempotencyKey;
import com.paymentplatform.payment.entity.Payment;
import com.paymentplatform.payment.mapper.PaymentMapper;
import com.paymentplatform.payment.repository.IdempotencyKeyRepository;
import com.paymentplatform.payment.repository.PaymentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {
    
    @Mock
    private PaymentRepository paymentRepository;
    
    @Mock
    private IdempotencyKeyRepository idempotencyKeyRepository;
    
    @Mock
    private PaymentMapper paymentMapper;
    
    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;
    
    @Mock
    private ObjectMapper objectMapper;
    
    @InjectMocks
    private PaymentService paymentService;
    
    private CreatePaymentRequest createRequest;
    
    @BeforeEach
    void setUp() {
        createRequest = CreatePaymentRequest.builder()
                .amount(BigDecimal.valueOf(100.00))
                .currency("USD")
                .customerId("CUST001")
                .merchantId("MERCH001")
                .idempotencyKey("IDEMP001")
                .description("Test payment")
                .build();
    }
    
    @Test
    void testCreatePayment_Success() {
        // Arrange
        Payment payment = Payment.builder()
                .id(UUID.randomUUID())
                .transactionId("TXN001")
                .amount(createRequest.getAmount())
                .currency(createRequest.getCurrency())
                .status(PaymentStatus.CREATED)
                .customerId(createRequest.getCustomerId())
                .merchantId(createRequest.getMerchantId())
                .build();
        
        PaymentResponse expectedResponse = PaymentResponse.builder()
                .id(payment.getId())
                .transactionId(payment.getTransactionId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(PaymentStatus.CREATED)
                .build();
        
        when(idempotencyKeyRepository.findByKey(createRequest.getIdempotencyKey()))
                .thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class)))
                .thenReturn(payment);
        when(paymentMapper.toResponse(payment))
                .thenReturn(expectedResponse);
        when(objectMapper.writeValueAsString(any()))
                .thenReturn("{}");
        
        // Act
        PaymentResponse response = paymentService.createPayment(createRequest, "TRACE001");
        
        // Assert
        assertNotNull(response);
        assertEquals(expectedResponse.getTransactionId(), response.getTransactionId());
        assertEquals(PaymentStatus.CREATED, response.getStatus());
        
        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(idempotencyKeyRepository, times(1)).save(any(IdempotencyKey.class));
    }
    
    @Test
    void testGetPayment_Success() {
        // Arrange
        UUID paymentId = UUID.randomUUID();
        Payment payment = Payment.builder()
                .id(paymentId)
                .transactionId("TXN001")
                .amount(BigDecimal.valueOf(100.00))
                .currency("USD")
                .status(PaymentStatus.CREATED)
                .build();
        
        PaymentResponse expectedResponse = PaymentResponse.builder()
                .id(payment.getId())
                .transactionId(payment.getTransactionId())
                .build();
        
        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.of(payment));
        when(paymentMapper.toResponse(payment))
                .thenReturn(expectedResponse);
        
        // Act
        PaymentResponse response = paymentService.getPayment(paymentId, "TRACE001");
        
        // Assert
        assertNotNull(response);
        assertEquals(expectedResponse.getId(), response.getId());
        
        verify(paymentRepository, times(1)).findById(paymentId);
    }
}
