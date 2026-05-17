package com.paymentplatform.payment.repository;

import com.paymentplatform.payment.entity.Payment;
import com.paymentplatform.common.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    
    Optional<Payment> findByTransactionId(String transactionId);
    
    List<Payment> findByCustomerId(String customerId);
    
    List<Payment> findByMerchantId(String merchantId);
    
    List<Payment> findByStatus(PaymentStatus status);
    
    List<Payment> findByStatusAndCreatedAtBetween(
            PaymentStatus status, 
            LocalDateTime startDate, 
            LocalDateTime endDate
    );
    
    List<Payment> findByCustomerIdAndStatus(String customerId, PaymentStatus status);
    
    long countByStatus(PaymentStatus status);
    
    long countByStatusAndCreatedAtBetween(
            PaymentStatus status, 
            LocalDateTime startDate, 
            LocalDateTime endDate
    );
}
