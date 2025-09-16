package kr.hhplus.be.server.repository;

import kr.hhplus.be.server.domain.Payment;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class PaymentRepository {
    private final Map<String, Payment> payments = new HashMap<>();

    public Optional<Payment> findByReservationId(String reservationId) {
        return payments.values().stream()
                .filter(p -> p.getReservationId().equals(reservationId))
                .findFirst();
    }

    public Payment save(Payment payment) {
        payments.put(payment.getPaymentId(), payment);
        return payment;
    }
}