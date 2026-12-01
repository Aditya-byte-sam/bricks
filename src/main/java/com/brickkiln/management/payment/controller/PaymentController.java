package com.brickkiln.management.payment.controller;

import com.brickkiln.management.payment.entity.Payment;
import com.brickkiln.management.payment.service.PaymentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    // Constructor injection
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<Payment> createPayment(@RequestBody Payment payment) {
        Payment createdPayment = paymentService.createPayment(payment);
        return ResponseEntity.ok(createdPayment);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Payment> updatePayment(@PathVariable Long id, @RequestBody Payment updates) {
        Payment updatedPayment = paymentService.updatePayment(id, updates);
        return ResponseEntity.ok(updatedPayment);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        Payment payment = paymentService.getPaymentById(id);
        return ResponseEntity.ok(payment);
    }

    @GetMapping
    public ResponseEntity<Page<Payment>> getAllPayments(Pageable pageable) {
        Page<Payment> payments = paymentService.getAllPayments(pageable);
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<Page<Payment>> getPaymentsByCustomer(@PathVariable Long customerId, Pageable pageable) {
        Page<Payment> payments = paymentService.getPaymentsByCustomer(customerId, pageable);
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/date-range")
    public ResponseEntity<Page<Payment>> getPaymentsByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            Pageable pageable) {
        Page<Payment> payments = paymentService.getPaymentsByDateRange(startDate, endDate, pageable);
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/customer/{customerId}/total")
    public ResponseEntity<BigDecimal> getTotalPaymentsByCustomer(@PathVariable Long customerId) {
        BigDecimal total = paymentService.getTotalPaymentsByCustomer(customerId);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/purchase/{purchaseId}")
    public ResponseEntity<Page<Payment>> getPaymentsByPurchase(@PathVariable Long purchaseId, Pageable pageable) {
        Page<Payment> payments = paymentService.getPaymentsByPurchase(purchaseId, pageable);
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/purchase/{purchaseId}/total")
    public ResponseEntity<BigDecimal> getTotalPaymentsByPurchase(@PathVariable Long purchaseId) {
        BigDecimal total = paymentService.getTotalPaymentsByPurchase(purchaseId);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/purchase/{purchaseId}/outstanding")
    public ResponseEntity<BigDecimal> getOutstandingAmountByPurchase(@PathVariable Long purchaseId) {
        BigDecimal outstanding = paymentService.getOutstandingAmountByPurchase(purchaseId);
        return ResponseEntity.ok(outstanding);
    }

    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<Page<Payment>> getPaymentsBySupplier(@PathVariable Long supplierId, Pageable pageable) {
        Page<Payment> payments = paymentService.getPaymentsBySupplier(supplierId, pageable);
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/supplier/{supplierId}/total")
    public ResponseEntity<BigDecimal> getTotalPaymentsBySupplier(@PathVariable Long supplierId) {
        BigDecimal total = paymentService.getTotalPaymentsBySupplier(supplierId);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/direction")
    public ResponseEntity<Page<Payment>> getPaymentsByDirection(
            @RequestParam Payment.PaymentDirection direction,
            Pageable pageable) {
        Page<Payment> payments = paymentService.getPaymentsByDirection(direction, pageable);
        return ResponseEntity.ok(payments);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Payment> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam Payment.PaymentStatus status) {
        Payment updatedPayment = paymentService.updatePaymentStatus(id, status);
        return ResponseEntity.ok(updatedPayment);
    }
}