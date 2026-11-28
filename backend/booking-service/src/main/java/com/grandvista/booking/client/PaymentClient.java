package com.grandvista.booking.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
public class PaymentClient {

    private final RestClient restClient;

    public PaymentClient() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8084")
                .build();
    }

    public PaymentResponse createPayment(
            Long bookingId,
            Long userId,
            BigDecimal amount,
            String paymentMethod) {

        PaymentRequest request = new PaymentRequest(
                bookingId,
                userId,
                amount,
                paymentMethod
        );

        return restClient.post()
                .uri("/api/payments")
                .body(request)
                .retrieve()
                .body(PaymentResponse.class);
    }

    public PaymentResponse processPayment(Long paymentId) {

        return restClient.patch()
                .uri("/api/payments/{id}/process", paymentId)
                .retrieve()
                .body(PaymentResponse.class);
    }

    public static class PaymentRequest {

        private Long bookingId;
        private Long userId;
        private BigDecimal amount;
        private String paymentMethod;

        public PaymentRequest(
                Long bookingId,
                Long userId,
                BigDecimal amount,
                String paymentMethod) {

            this.bookingId = bookingId;
            this.userId = userId;
            this.amount = amount;
            this.paymentMethod = paymentMethod;
        }

        public Long getBookingId() {
            return bookingId;
        }

        public Long getUserId() {
            return userId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }
    }

    public static class PaymentResponse {

        private Long id;
        private Long bookingId;
        private Long userId;
        private BigDecimal amount;
        private String paymentMethod;
        private String status;
        private String transactionId;

        public PaymentResponse() {
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getBookingId() {
            return bookingId;
        }

        public void setBookingId(Long bookingId) {
            this.bookingId = bookingId;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public void setPaymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getTransactionId() {
            return transactionId;
        }

        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }
    }
}