package kr.hhplus.be.server.service;

import kr.hhplus.be.server.domain.UserBalance;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserBalanceServiceTest {
    @Mock
    private UserBalanceRepository userBalanceRepository;

    @InjectMocks
    private UserBalanceService userBalanceService;

    @Test
    void chargeBalance_existingUser_success() {
        String userId = "user-uuid-1234";
        UserBalance existing = new UserBalance(userId, 10000, LocalDateTime.now());
        when(userBalanceRepository.findByUserId(userId)).thenReturn(Optional.of(existing));
        when(userBalanceRepository.save(any(UserBalance.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserBalance result = userBalanceService.chargeBalance(userId, 50000, "CARD");

        assertEquals(60000, result.getBalance());
        verify(userBalanceRepository).save(any(UserBalance.class));
    }

    @Test
    void chargeBalance_newUser_success() {
        String userId = "user-uuid-5678";
        when(userBalanceRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(userBalanceRepository.save(any(UserBalance.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserBalance result = userBalanceService.chargeBalance(userId, 50000, "CARD");

        assertEquals(50000, result.getBalance());
        verify(userBalanceRepository).save(any(UserBalance.class));
    }

    @Test
    void chargeBalance_invalidAmount() {
        assertThrows(IllegalArgumentException.class, () -> userBalanceService.chargeBalance("user-uuid-1234", -100, "CARD"));
    }

    @Test
    void chargeBalance_overflow() {
        String userId = "user-uuid-1234";
        UserBalance existing = new UserBalance(userId, Integer.MAX_VALUE - 100, LocalDateTime.now());
        when(userBalanceRepository.findByUserId(userId)).thenReturn(Optional.of(existing));

        assertThrows(IllegalStateException.class, () -> userBalanceService.chargeBalance(userId, 200, "CARD"));
    }

    @Test
    void getBalance_success() {
        String userId = "user-uuid-1234";
        UserBalance balance = new UserBalance(userId, 100000, LocalDateTime.now());
        when(userBalanceRepository.findByUserId(userId)).thenReturn(Optional.of(balance));

        Optional<UserBalance> result = userBalanceService.getBalance(userId);
        assertEquals(100000, result.get().getBalance());
    }

    @Test
    void getBalance_notFound() {
        when(userBalanceRepository.findByUserId("user-uuid-9999")).thenReturn(Optional.empty());

        Optional<UserBalance> result = userBalanceService.getBalance("user-uuid-9999");
        assertEquals(Optional.empty(), result);
    }
}