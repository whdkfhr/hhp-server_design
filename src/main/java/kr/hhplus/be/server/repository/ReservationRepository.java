package kr.hhplus.be.server.repository;

import kr.hhplus.be.server.domain.Reservation;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// clean
@Repository
public class ReservationRepository {
    private final Map<String, Reservation> reservations = new HashMap<>();

    public Optional<Reservation> findById(String reservationId) {
        return Optional.ofNullable(reservations.get(reservationId));
    }

    public Reservation save(Reservation reservation) {
        reservations.put(reservation.getReservationId(), reservation);
        return reservation;
    }

    public boolean lockSeat(int concertId, int dateId, int seatNumber, String userId, LocalDateTime expireAt) {
        // Redis 락 시뮬레이션 (실제로는 Redis 사용)
        return true; // 성공 가정
    }

    public boolean releaseSeat(String reservationId) {
        // 락 해제 로직
        return true;
    }
}
