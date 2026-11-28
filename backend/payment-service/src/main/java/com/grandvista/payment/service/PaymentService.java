package com.grandvista.payment.service;

import com.grandvista.payment.entity.Payment;
import com.grandvista.payment.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public Payment createPayment(Payment payment) {

        if (payment.getBookingId() == null) {
            throw new RuntimeException("Booking ID is required");
        }

        if (payment.getUserId() == null) {
            throw new RuntimeException("User ID is required");
        }

        if (payment.getAmount() == null
                || payment.getAmount().signum() <= 0) {
            throw new RuntimeException("Payment amount must be greater than zero");
        }

        payment.setStatus("PENDING");
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    @Transactional
    public Payment processPayment(Long id) {

        Payment payment = getPaymentById(id);

        if (!"PENDING".equals(payment.getStatus())) {
            throw new RuntimeException(
                    "Only pending payments can be processed"
            );
        }

        payment.setStatus("PROCESSING");
        payment.setUpdatedAt(LocalDateTime.now());

        payment.setStatus("SUCCESS");
        payment.setTransactionId(
                "GV-" + UUID.randomUUID()
        );
        payment.setUpdatedAt(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    @Transactional
    public Payment failPayment(Long id) {

        Payment payment = getPaymentById(id);

        if ("SUCCESS".equals(payment.getStatus())) {
            throw new RuntimeException(
                    "Successful payment cannot be marked as failed"
            );
        }

        payment.setStatus("FAILED");
        payment.setUpdatedAt(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    public Payment getPaymentById(Long id) {

        return paymentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public List<Payment> getPaymentsByBooking(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId);
    }

    public List<Payment> getPaymentsByUser(Long userId) {
        return paymentRepository.findByUserId(userId);
    }

    public List<Payment> getPaymentsByStatus(String status) {
        return paymentRepository.findByStatus(status);
    }

    @Transactional
    public Payment refundPayment(Long id) {

        Payment payment = getPaymentById(id);

        if (!"SUCCESS".equals(payment.getStatus())) {
            throw new RuntimeException(
                    "Only successful payments can be refunded"
            );
        }

        payment.setStatus("REFUNDED");
        payment.setUpdatedAt(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    public void deletePayment(Long id) {

        if (!paymentRepository.existsById(id)) {
            throw new RuntimeException("Payment not found");
        }

        paymentRepository.deleteById(id);
    }
}