package kr.hhplus.be.server.service;

import kr.hhplus.be.server.domain.UserBalance;
import kr.hhplus.be.server.repository.UserBalanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

// layerd
@Service
public class UserBalanceService {
    private final UserBalanceRepository userBalanceRepository;

    public UserBalanceService(UserBalanceRepository userBalanceRepository) {
        this.userBalanceRepository = userBalanceRepository;
    }

    public Optional<UserBalance> getBalance(String userId) {
        return userBalanceRepository.findByUserId(userId);
    }

    @Transactional
    public UserBalance chargeBalance(String userId, int amount, String paymentMethod) {
        if (amount <= 0) {
            throw new IllegalArgumentException("충전 금액은 0보다 커야 합니다.");
        }
        UserBalance balance = userBalanceRepository.findByUserId(userId)
                .orElseGet(() -> new UserBalance(userId, 0, LocalDateTime.now()));
        int newBalance = balance.getBalance() + amount;
        if (newBalance < 0 || newBalance < balance.getBalance()) {
            throw new IllegalStateException("충전 후 잔액이 최대값을 초과합니다.");
        }
        balance.setBalance(newBalance);
        balance.setLastChargedAt(LocalDateTime.now());
        return userBalanceRepository.save(balance);
    }
}
