package com.xingcha.mall.wallet.vo;

import com.xingcha.mall.wallet.entity.Wallet;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

/**
 * 钱包余额视图。
 */
public record WalletView(
        Long id,
        Long userId,
        BigDecimal balance,
        boolean payPasswordSet,
        String updatedAt
) {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static WalletView from(Wallet wallet) {
        return new WalletView(
                wallet.getId(),
                wallet.getUserId(),
                wallet.getBalance(),
                wallet.getPayPasswordHash() != null && !wallet.getPayPasswordHash().isBlank(),
                wallet.getUpdatedAt() == null ? null : wallet.getUpdatedAt().format(TIME_FORMAT)
        );
    }
}
