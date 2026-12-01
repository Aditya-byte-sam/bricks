package com.brickkiln.management.payment.repository;

import com.brickkiln.management.payment.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByPaymentNumber(String paymentNumber);

    @Query("SELECT p FROM Payment p WHERE p.customer.id = :customerId")
    Page<Payment> findByCustomerId(@Param("customerId") Long customerId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.customer.id = :customerId AND p.status = 'COMPLETED' AND p.direction = 'INCOMING'")
    BigDecimal getTotalPaymentsByCustomer(@Param("customerId") Long customerId);

    @Query("SELECT p FROM Payment p WHERE p.purchase.id = :purchaseId")
    Page<Payment> findByPurchaseId(@Param("purchaseId") Long purchaseId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.purchase.id = :purchaseId AND p.status = 'COMPLETED'")
    BigDecimal getTotalPaymentsByPurchase(@Param("purchaseId") Long purchaseId);

    @Query("SELECT p FROM Payment p WHERE p.supplier.id = :supplierId")
    Page<Payment> findBySupplierId(@Param("supplierId") Long supplierId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.supplier.id = :supplierId AND p.status = 'COMPLETED' AND p.direction = 'OUTGOING'")
    BigDecimal getTotalPaymentsBySupplier(@Param("supplierId") Long supplierId);

    @Query("SELECT p FROM Payment p WHERE p.paymentDate BETWEEN :startDate AND :endDate")
    Page<Payment> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, Pageable pageable);

    @Query("SELECT p FROM Payment p WHERE p.direction = :direction")
    Page<Payment> findByDirection(@Param("direction") Payment.PaymentDirection direction, Pageable pageable);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.paymentDate >= :startDate AND p.status = 'COMPLETED' AND p.direction = 'INCOMING'")
    BigDecimal getTotalIncomingPaymentsSince(@Param("startDate") LocalDate startDate);
}
