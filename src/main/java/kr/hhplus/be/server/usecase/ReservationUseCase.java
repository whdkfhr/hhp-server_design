package kr.hhplus.be.server.usecase;

import kr.hhplus.be.server.domain.Payment;
import kr.hhplus.be.server.domain.Reservation;
import kr.hhplus.be.server.domain.UserBalance;
import kr.hhplus.be.server.repository.PaymentRepository;
import kr.hhplus.be.server.repository.ReservationRepository;
import kr.hhplus.be.server.repository.UserBalanceRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

// clean
@Component
public class ReservationUseCase {
    private final ReservationRepository reservationRepository;
    private final PaymentRepository paymentRepository;
    private final UserBalanceRepository userBalanceRepository;
    private static final int EXPIRATION_MINUTES = 5;

    public ReservationUseCase(ReservationRepository reservationRepository, PaymentRepository paymentRepository, UserBalanceRepository userBalanceRepository) {
        this.reservationRepository = reservationRepository;
        this.paymentRepository = paymentRepository;
        this.userBalanceRepository = userBalanceRepository;
    }

    @Transactional
    public Reservation reserveSeat(int concertId, int dateId, int seatNumber, String userId) {
        String reservationId = UUID.randomUUID().toString();
        LocalDateTime expireAt = LocalDateTime.now().plusMinutes(EXPIRATION_MINUTES);

        if (!reservationRepository.lockSeat(concertId, dateId, seatNumber, userId, expireAt)) {
            throw new IllegalStateException("좌석이 이미 점유되었습니다.");
        }

        Reservation reservation = new Reservation(reservationId, concertId, dateId, seatNumber, userId, expireAt);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public Payment processPayment(String reservationId, String userId, String paymentMethod) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalStateException("예약을 찾을 수 없습니다."));

        if (reservation.isExpired()) {
            reservation.expire();
            reservationRepository.releaseSeat(reservationId);
            reservationRepository.save(reservation); // 상태 업데이트 저장
            throw new IllegalStateException("예약이 만료되었습니다.");
        }

        int seatPrice = 50000; // SEAT 테이블에서 조회 시뮬 (실제로는 조회)
        UserBalance balance = userBalanceRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("잔액 정보가 없습니다."));
        if (balance.getBalance() < seatPrice) {
            throw new IllegalStateException("잔액이 부족합니다. 현재: " + balance.getBalance() + ", 필요: " + seatPrice);
        }

        balance.setBalance(balance.getBalance() - seatPrice);
        userBalanceRepository.save(balance);

        String paymentId = UUID.randomUUID().toString();
        Payment payment = new Payment(paymentId, reservationId, userId, seatPrice, paymentMethod);
        payment.complete(); // Rich Domain 로직 호출

        payment = paymentRepository.save(payment);

        reservation.confirm(); // Rich Domain 로직 호출
        reservationRepository.save(reservation);

        return payment;
    }
}
