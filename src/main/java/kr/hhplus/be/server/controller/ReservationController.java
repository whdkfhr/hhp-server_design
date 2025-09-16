package kr.hhplus.be.server.controller;

import kr.hhplus.be.server.domain.Payment;
import kr.hhplus.be.server.domain.Reservation;
import kr.hhplus.be.server.usecase.ReservationUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

// clean
@Controller
@RequestMapping("/api/v1")
public class ReservationController {
    private final ReservationUseCase reservationUseCase;

    public ReservationController(ReservationUseCase reservationUseCase) {
        this.reservationUseCase = reservationUseCase;
    }

    @PostMapping("/reservations")
    public ResponseEntity<Reservation> reserveSeat(@RequestBody ReservationRequest request) {
        Reservation reservation = reservationUseCase.reserveSeat(request.concertId, request.dateId, request.seatNumber, request.userId);
        return ResponseEntity.ok(reservation);
    }

    @PostMapping("/payments")
    public ResponseEntity<Payment> processPayment(@RequestBody PaymentRequest request) {
        Payment payment = reservationUseCase.processPayment(request.reservationId, request.userId, request.paymentMethod);
        return ResponseEntity.ok(payment);
    }

    record ReservationRequest(int concertId, int dateId, int seatNumber, String userId) {}
    record PaymentRequest(String reservationId, String userId, String paymentMethod) {}
}
