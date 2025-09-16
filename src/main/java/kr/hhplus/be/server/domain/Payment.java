package kr.hhplus.be.server.domain;

import java.time.LocalDateTime;

// clean
public class Payment {
    private String paymentId;
    private String reservationId;
    private String userId;
    private int amount;
    private String paymentMethod;
    private String paymentStatus;
    private LocalDateTime paidAt;

    // constructor
    public Payment(String paymentId, String reservationId, String userId, int amount, String paymentMethod) {
        this.paymentId = paymentId;
        this.reservationId = reservationId;
        this.userId = userId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = "PENDING";
        this.paidAt = null;
    }

    // getter & setter
    public String getPaymentId() { return paymentId; }
    public String getReservationId() { return reservationId; }
    public String getUserId() { return userId; }
    public int getAmount() { return amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }

    // 비즈니스 로직
    public void complete() {
        if("COMPLETED".equals(paymentStatus)) {
            throw new IllegalStateException("Payment already completed.");
        }
        this.paymentStatus = "COMPLETED";
        this.paidAt = LocalDateTime.now();
    }

    public void fail() {
        this.paymentStatus = "FAILED";
    }
}
