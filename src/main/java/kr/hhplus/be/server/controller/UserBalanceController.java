package kr.hhplus.be.server.controller;

import kr.hhplus.be.server.domain.UserBalance;
import kr.hhplus.be.server.service.UserBalanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

// layered
@Controller
@RequestMapping("/api/v1/users")
public class UserBalanceController {
    private final UserBalanceService userBalanceService;

    public UserBalanceController(UserBalanceService userBalanceService){
        this.userBalanceService = userBalanceService;
    }

    @GetMapping("/{userId}/balance")
    public ResponseEntity<UserBalance> getBalance(@PathVariable String userId) {
        return userBalanceService.getBalance(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{userId}/balance/charge")
    public ResponseEntity<UserBalance> chargeBalance(
            @PathVariable String userId,
            @RequestBody ChargeRequest request) {
        UserBalance balance = userBalanceService.chargeBalance(userId, request.amount, request.paymentMethod);
        return ResponseEntity.ok(balance);
    }

    record ChargeRequest(int amount, String paymentMethod) {}
}

