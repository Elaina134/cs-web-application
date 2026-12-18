package com.xingcha.mall.wallet.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 顾客钱包。每个 CUSTOMER 唯一一行。
 */
public class Wallet {

    private Long id;
    private Long userId;
    private BigDecimal balance;
    private String payPasswordHash;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getPayPasswordHash() {
        return payPasswordHash;
    }

    public void setPayPasswordHash(String payPasswordHash) {
        this.payPasswordHash = payPasswordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
