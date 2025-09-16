package kr.hhplus.be.server.usecase;

import kr.hhplus.be.server.domain.Payment;
import kr.hhplus.be.server.domain.Reservation;
import kr.hhplus.be.server.domain.UserBalance;
import kr.hhplus.be.server.repository.PaymentRepository;
import kr.hhplus.be.server.repository.ReservationRepository;
import kr.hhplus.be.server.repository.UserBalanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationUseCaseTest {
    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private UserBalanceRepository userBalanceRepository;

    @InjectMocks
    private ReservationUseCase reservationUseCase;

    @Test
    void reserveSeat_success() {
        String userId = "user-uuid-1234";
        when(reservationRepository.lockSeat(eq(1), eq(1), eq(1), eq(userId), any(LocalDateTime.class))).thenReturn(true);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Reservation result = reservationUseCase.reserveSeat(1, 1, 1, userId);

        assertEquals("PENDING", result.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void reserveSeat_seatOccupied() {
        when(reservationRepository.lockSeat(1, 1, 1, "user-uuid-1234", any(LocalDateTime.class))).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> reservationUseCase.reserveSeat(1, 1, 1, "user-uuid-1234"));
    }

    @Test
    void processPayment_success() {
        String userId = "user-uuid-1234";
        String reservationId = "rsv-1234";
        Reservation reservation = new Reservation(reservationId, 1, 1, 1, userId, LocalDateTime.now().plusMinutes(10));
        UserBalance balance = new UserBalance(userId, 60000, LocalDateTime.now());
        Payment payment = new Payment("pay-1234", reservationId, userId, 50000, "BALANCE");

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(userBalanceRepository.findByUserId(userId)).thenReturn(Optional.of(balance));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment p = invocation.getArgument(0);
            p.complete(); // Rich Domain 시뮬
            return p;
        });
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(userBalanceRepository.save(any(UserBalance.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = reservationUseCase.processPayment(reservationId, userId, "BALANCE");

        assertEquals("COMPLETED", result.getPaymentStatus());
        assertEquals("CONFIRMED", reservation.getStatus());
        assertEquals(10000, balance.getBalance());
        verify(reservationRepository).save(any(Reservation.class));
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void processPayment_insufficientBalance() {
        String userId = "user-uuid-1234";
        String reservationId = "rsv-1234";
        Reservation reservation = new Reservation(reservationId, 1, 1, 1, userId, LocalDateTime.now().plusMinutes(10));
        UserBalance balance = new UserBalance(userId, 40000, LocalDateTime.now());

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(userBalanceRepository.findByUserId(userId)).thenReturn(Optional.of(balance));

        assertThrows(IllegalStateException.class, () -> reservationUseCase.processPayment(reservationId, userId, "BALANCE"));
        verify(userBalanceRepository, never()).save(any());
    }

    @Test
    void processPayment_expiredReservation() {
        String userId = "user-uuid-1234";
        String reservationId = "rsv-1234";
        Reservation reservation = new Reservation(reservationId, 1, 1, 1, userId, LocalDateTime.now().minusMinutes(10));

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThrows(IllegalStateException.class, () -> reservationUseCase.processPayment(reservationId, userId, "BALANCE"));

        assertEquals("EXPIRED", reservation.getStatus()); // Rich Domain expire() 호출 확인
        verify(reservationRepository).releaseSeat(reservationId);
        verify(reservationRepository).save(any(Reservation.class));
    }


}