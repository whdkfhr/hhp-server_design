package kr.hhplus.be.server.repository;

import kr.hhplus.be.server.domain.UserBalance;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// layerd
@Repository
public class UserBalanceRepository {
    private final Map<String, UserBalance> balances = new HashMap<>();

    public Optional<UserBalance> findByUserId(String userId) {
        return Optional.ofNullable(balances.get(userId));
    }

    public UserBalance save(UserBalance userBalance) {
        balances.put(userBalance.getUserId(), userBalance);
        return userBalance;
    }
}
