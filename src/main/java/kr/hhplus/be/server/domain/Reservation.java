package kr.hhplus.be.server.domain;

import java.time.LocalDateTime;

// clean
public class Reservation {
    private String reservationId;
    private int concertId;
    private int dateId;
    private int seatNumber;
    private String userId;
    private String status;  // PENDING, CONFIRMED, EXPIRED
    private LocalDateTime expireAt;

    // constructor
    public Reservation(String reservationId, int concertId, int dateId, int seatNumber, String userId, LocalDateTime expireAt) {
        this.reservationId = reservationId;
        this.concertId = concertId;
        this.dateId = dateId;
        this.seatNumber = seatNumber;
        this.userId = userId;
        this.status = "PENDING";
        this.expireAt = expireAt;
    }

    // getter & setter
    public String getReservationId() { return reservationId; }
    public int getConcertId() { return concertId; }
    public int getDateId() { return dateId; }
    public int getSeatNumber() { return seatNumber; }
    public String getUserId() { return userId; }
    public String getStatus() { return status; }
    public LocalDateTime getExpiredAt() { return expireAt; }
    public void setStatus(String status) { this.status = status; }
    public void setExpiredAt(LocalDateTime expiredAt) { this.expireAt = expiredAt; }

    // 비즈니스 로직
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expireAt);
    }

    public void confirm() {
        if(isExpired()) {
            throw new IllegalStateException("Cannot confirm expired reservation.");
        }
        if(!"PENDING".equals(status)) {
            throw new IllegalStateException("Reservation is not PENDING state");
        }
        this.status = "CONFIRMED";
    }

    public void expire() {
        this.status = "EXPIRED";
    }
}
