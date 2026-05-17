package com.paymentplatform.payment.controller;

import com.paymentplatform.common.dto.ApiResponse;
import com.paymentplatform.payment.dto.CreatePaymentRequest;
import com.paymentplatform.payment.dto.PaymentResponse;
import com.paymentplatform.payment.dto.UpdatePaymentStatusRequest;
import com.paymentplatform.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.ParameterObject;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Payment Management", description = "APIs for payment processing and management")
public class PaymentController {
    
    private final PaymentService paymentService;
    
    /**
     * Create a new payment transaction
     */
    @PostMapping
    @Operation(
            summary = "Create Payment",
            description = "Creates a new payment transaction with idempotency support"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Payment created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Duplicate request")
    })
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(
            @Valid @RequestBody CreatePaymentRequest request,
            HttpServletRequest httpRequest
    ) {
        String traceId = extractTraceId(httpRequest);
        log.info("POST /api/v1/payments - Creating payment [traceId: {}]", traceId);
        
        PaymentResponse response = paymentService.createPayment(request, traceId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Payment created successfully"));
    }
    
    /**
     * Get payment by ID
     */
    @GetMapping("/{paymentId}")
    @Operation(
            summary = "Get Payment by ID",
            description = "Retrieves payment details by payment ID"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Payment found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Payment not found")
    })
    public ResponseEntity<ApiResponse<PaymentResponse>> getPayment(
            @Parameter(description = "Payment ID", required = true)
            @PathVariable UUID paymentId,
            HttpServletRequest httpRequest
    ) {
        String traceId = extractTraceId(httpRequest);
        log.info("GET /api/v1/payments/{} - Fetching payment [traceId: {}]", paymentId, traceId);
        
        PaymentResponse response = paymentService.getPayment(paymentId, traceId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * Get payment by transaction ID
     */
    @GetMapping("/transaction/{transactionId}")
    @Operation(
            summary = "Get Payment by Transaction ID",
            description = "Retrieves payment details by transaction ID"
    )
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByTransactionId(
            @Parameter(description = "Transaction ID", required = true)
            @PathVariable String transactionId,
            HttpServletRequest httpRequest
    ) {
        String traceId = extractTraceId(httpRequest);
        log.info("GET /api/v1/payments/transaction/{} - Fetching payment [traceId: {}]", transactionId, traceId);
        
        PaymentResponse response = paymentService.getPaymentByTransactionId(transactionId, traceId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * Get payments by customer ID
     */
    @GetMapping("/customer/{customerId}")
    @Operation(
            summary = "Get Payments by Customer",
            description = "Retrieves all payments for a customer with pagination"
    )
    public ResponseEntity<ApiResponse<Page<PaymentResponse>>> getPaymentsByCustomer(
            @Parameter(description = "Customer ID", required = true)
            @PathVariable String customerId,
            @ParameterObject Pageable pageable,
            HttpServletRequest httpRequest
    ) {
        String traceId = extractTraceId(httpRequest);
        log.info("GET /api/v1/payments/customer/{} - Fetching payments [traceId: {}]", customerId, traceId);
        
        Page<PaymentResponse> response = paymentService.getPaymentsByCustomer(customerId, pageable, traceId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * Update payment status
     */
    @PutMapping("/{paymentId}/status")
    @Operation(
            summary = "Update Payment Status",
            description = "Updates the status of a payment transaction"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Payment status updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Payment not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid status transition")
    })
    public ResponseEntity<ApiResponse<PaymentResponse>> updatePaymentStatus(
            @Parameter(description = "Payment ID", required = true)
            @PathVariable UUID paymentId,
            @Valid @RequestBody UpdatePaymentStatusRequest request,
            HttpServletRequest httpRequest
    ) {
        String traceId = extractTraceId(httpRequest);
        log.info("PUT /api/v1/payments/{}/status - Updating status [traceId: {}]", paymentId, traceId);
        
        PaymentResponse response = paymentService.updatePaymentStatus(paymentId, request, traceId);
        return ResponseEntity.ok(ApiResponse.success(response, "Payment status updated successfully"));
    }
    
    /**
     * Get payment statistics
     */
    @GetMapping("/stats/summary")
    @Operation(
            summary = "Get Payment Statistics",
            description = "Retrieves payment statistics by status"
    )
    public ResponseEntity<ApiResponse<Map<String, Long>>> getStatistics(
            HttpServletRequest httpRequest
    ) {
        String traceId = extractTraceId(httpRequest);
        log.info("GET /api/v1/payments/stats/summary - Fetching statistics [traceId: {}]", traceId);
        
        Map<String, Long> stats = paymentService.getPaymentStatistics(traceId);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(
            summary = "Health Check",
            description = "Checks if the payment service is running"
    )
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("Payment service is healthy"));
    }
    
    /**
     * Extract trace ID from request headers
     */
    private String extractTraceId(HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-ID");
        if (traceId == null || traceId.isEmpty()) {
            traceId = UUID.randomUUID().toString();
        }
        return traceId;
    }
}
