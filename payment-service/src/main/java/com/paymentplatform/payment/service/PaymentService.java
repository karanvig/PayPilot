package com.paymentplatform.payment.service;

import com.paymentplatform.common.dto.ApiResponse;
import com.paymentplatform.common.enums.PaymentStatus;
import com.paymentplatform.common.exception.PaymentPlatformException;
import com.paymentplatform.common.exception.PaymentValidationException;
import com.paymentplatform.payment.dto.CreatePaymentRequest;
import com.paymentplatform.payment.dto.PaymentResponse;
import com.paymentplatform.payment.dto.UpdatePaymentStatusRequest;
import com.paymentplatform.payment.entity.IdempotencyKey;
import com.paymentplatform.payment.entity.Payment;
import com.paymentplatform.payment.mapper.PaymentMapper;
import com.paymentplatform.payment.repository.IdempotencyKeyRepository;
import com.paymentplatform.payment.repository.PaymentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final PaymentMapper paymentMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    @Value("${app.kafka.topics.payment-created:payment-created}")
    private String paymentCreatedTopic;
    
    @Value("${app.kafka.topics.payment-success:payment-success}")
    private String paymentSuccessTopic;
    
    @Value("${app.kafka.topics.payment-failed:payment-failed}")
    private String paymentFailedTopic;
    
    @Value("${app.idempotency.ttl-seconds:3600}")
    private Long idempotencyTtlSeconds;
    
    /**
     * Create a new payment with idempotency handling
     */
    @Transactional
    public PaymentResponse createPayment(CreatePaymentRequest request, String traceId) {
        log.info("Creating payment with idempotency key: {} [traceId: {}]", request.getIdempotencyKey(), traceId);
        
        // Check idempotency
        var existingKey = idempotencyKeyRepository.findByKey(request.getIdempotencyKey());
        if (existingKey.isPresent()) {
            log.info("Idempotent request detected for key: {} [traceId: {}]", request.getIdempotencyKey(), traceId);
            try {
                PaymentResponse cachedResponse = objectMapper.readValue(
                        existingKey.get().getResponseData(), 
                        PaymentResponse.class
                );
                log.info("Returning cached response for idempotency key: {} [traceId: {}]", 
                        request.getIdempotencyKey(), traceId);
                return cachedResponse;
            } catch (Exception e) {
                log.error("Error deserializing cached response [traceId: {}]", traceId, e);
                throw new PaymentPlatformException("Error processing idempotent request", "IDEMPOTENCY_ERROR", e);
            }
        }
        
        // Create payment
        Payment payment = Payment.builder()
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .status(PaymentStatus.CREATED)
                .description(request.getDescription())
                .customerId(request.getCustomerId())
                .merchantId(request.getMerchantId())
                .retryCount(0)
                .build();
        
        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment created with transaction ID: {} [traceId: {}]", 
                savedPayment.getTransactionId(), traceId);
        
        // Store idempotency key
        try {
            PaymentResponse response = paymentMapper.toResponse(savedPayment);
            IdempotencyKey idempotencyKey = IdempotencyKey.builder()
                    .key(request.getIdempotencyKey())
                    .transactionId(savedPayment.getTransactionId())
                    .responseData(objectMapper.writeValueAsString(response))
                    .expiresAt(LocalDateTime.now().plusSeconds(idempotencyTtlSeconds))
                    .build();
            
            idempotencyKeyRepository.save(idempotencyKey);
            log.debug("Idempotency key stored for transaction: {} [traceId: {}]", 
                    savedPayment.getTransactionId(), traceId);
            
            // Publish event
            publishPaymentEvent(savedPayment, paymentCreatedTopic, traceId);
            
            return response;
        } catch (Exception e) {
            log.error("Error storing idempotency key [traceId: {}]", traceId, e);
            throw new PaymentPlatformException("Error creating payment", "PAYMENT_CREATE_ERROR", e);
        }
    }
    
    /**
     * Get payment by ID
     */
    @Transactional(readOnly = true)
    public PaymentResponse getPayment(UUID paymentId, String traceId) {
        log.info("Fetching payment: {} [traceId: {}]", paymentId, traceId);
        
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> {
                    log.warn("Payment not found: {} [traceId: {}]", paymentId, traceId);
                    return new PaymentValidationException("Payment not found", "PAYMENT_NOT_FOUND");
                });
        
        return paymentMapper.toResponse(payment);
    }
    
    /**
     * Get payment by transaction ID
     */
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByTransactionId(String transactionId, String traceId) {
        log.info("Fetching payment by transaction ID: {} [traceId: {}]", transactionId, traceId);
        
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> {
                    log.warn("Payment not found for transaction: {} [traceId: {}]", transactionId, traceId);
                    return new PaymentValidationException("Payment not found", "PAYMENT_NOT_FOUND");
                });
        
        return paymentMapper.toResponse(payment);
    }
    
    /**
     * Get payments by customer ID
     */
    @Transactional(readOnly = true)
    public Page<PaymentResponse> getPaymentsByCustomer(String customerId, Pageable pageable, String traceId) {
        log.info("Fetching payments for customer: {} [traceId: {}]", customerId, traceId);
        
        List<Payment> payments = paymentRepository.findByCustomerId(customerId);
        List<PaymentResponse> responses = payments.stream()
                .map(paymentMapper::toResponse)
                .collect(Collectors.toList());
        
        return new PageImpl<>(responses, pageable, responses.size());
    }
    
    /**
     * Update payment status
     */
    @Transactional
    public PaymentResponse updatePaymentStatus(
            UUID paymentId, 
            UpdatePaymentStatusRequest request, 
            String traceId
    ) {
        log.info("Updating payment status: {} -> {} [traceId: {}]", paymentId, request.getStatus(), traceId);
        
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> {
                    log.warn("Payment not found for status update: {} [traceId: {}]", paymentId, traceId);
                    return new PaymentValidationException("Payment not found", "PAYMENT_NOT_FOUND");
                });
        
        validateStatusTransition(payment.getStatus(), request.getStatus(), traceId);
        
        payment.setStatus(request.getStatus());
        payment.setLastErrorMessage(request.getErrorMessage());
        
        if (request.getStatus() == PaymentStatus.SUCCESS || request.getStatus() == PaymentStatus.FAILED) {
            payment.setCompletedAt(LocalDateTime.now());
        }
        
        Payment updatedPayment = paymentRepository.save(payment);
        log.info("Payment status updated: {} -> {} [traceId: {}]", 
                paymentId, request.getStatus(), traceId);
        
        // Publish event
        String topic = request.getStatus() == PaymentStatus.SUCCESS ? paymentSuccessTopic : paymentFailedTopic;
        publishPaymentEvent(updatedPayment, topic, traceId);
        
        return paymentMapper.toResponse(updatedPayment);
    }
    
    /**
     * Increment retry count for a payment
     */
    @Transactional
    public void incrementRetryCount(UUID paymentId, String traceId) {
        log.info("Incrementing retry count for payment: {} [traceId: {}]", paymentId, traceId);
        
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentValidationException("Payment not found", "PAYMENT_NOT_FOUND"));
        
        payment.setRetryCount(payment.getRetryCount() + 1);
        payment.setStatus(PaymentStatus.RETRYING);
        paymentRepository.save(payment);
        
        log.debug("Retry count incremented to: {} for payment: {} [traceId: {}]", 
                payment.getRetryCount(), paymentId, traceId);
    }
    
    /**
     * Get payment statistics
     */
    @Transactional(readOnly = true)
    public Map<String, Long> getPaymentStatistics(String traceId) {
        log.info("Fetching payment statistics [traceId: {}]", traceId);
        
        Map<String, Long> stats = new java.util.HashMap<>();
        stats.put("CREATED", paymentRepository.countByStatus(PaymentStatus.CREATED));
        stats.put("PROCESSING", paymentRepository.countByStatus(PaymentStatus.PROCESSING));
        stats.put("SUCCESS", paymentRepository.countByStatus(PaymentStatus.SUCCESS));
        stats.put("FAILED", paymentRepository.countByStatus(PaymentStatus.FAILED));
        stats.put("RETRYING", paymentRepository.countByStatus(PaymentStatus.RETRYING));
        
        return stats;
    }
    
    /**
     * Validate status transition
     */
    private void validateStatusTransition(PaymentStatus currentStatus, PaymentStatus newStatus, String traceId) {
        // Define valid transitions
        boolean isValid = switch (currentStatus) {
            case CREATED -> newStatus == PaymentStatus.PROCESSING || newStatus == PaymentStatus.FAILED;
            case PROCESSING -> newStatus == PaymentStatus.SUCCESS || newStatus == PaymentStatus.FAILED 
                    || newStatus == PaymentStatus.RETRYING;
            case RETRYING -> newStatus == PaymentStatus.SUCCESS || newStatus == PaymentStatus.FAILED;
            case SUCCESS, FAILED -> false; // Terminal states
        };
        
        if (!isValid) {
            log.warn("Invalid status transition: {} -> {} [traceId: {}]", currentStatus, newStatus, traceId);
            throw new PaymentValidationException(
                    String.format("Invalid status transition from %s to %s", currentStatus, newStatus),
                    "INVALID_STATUS_TRANSITION"
            );
        }
    }
    
    /**
     * Publish payment event to Kafka
     */
    private void publishPaymentEvent(Payment payment, String topic, String traceId) {
        try {
            PaymentResponse event = paymentMapper.toResponse(payment);
            kafkaTemplate.send(topic, payment.getTransactionId(), event);
            log.info("Payment event published to topic: {} for transaction: {} [traceId: {}]", 
                    topic, payment.getTransactionId(), traceId);
        } catch (Exception e) {
            log.error("Error publishing payment event to topic: {} [traceId: {}]", topic, traceId, e);
            // Don't fail the request if event publishing fails
        }
    }
}
