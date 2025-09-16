package kr.hhplus.be.server.domain;

import java.time.LocalDateTime;

// layered
public class UserBalance {
    private String userId;
    private int balance;
    private LocalDateTime lastChargedAt;

    public UserBalance(String userId, int balance, LocalDateTime lastChargedAt) {
        this.userId = userId;
        this.balance = balance;
        this.lastChargedAt = lastChargedAt;
    }

    public String getUserId() { return userId; }
    public int getBalance() { return balance; }
    public void setBalance(int balance) { this.balance = balance; }
    public LocalDateTime getLastChargedAt() { return lastChargedAt; }
    public void setLastChargedAt(LocalDateTime lastChargedAt) { this.lastChargedAt = lastChargedAt; }
}
