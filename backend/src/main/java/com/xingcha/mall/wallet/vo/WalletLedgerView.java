package com.xingcha.mall.wallet.vo;

import com.xingcha.mall.wallet.entity.WalletLedger;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

/**
 * 钱包流水视图。
 */
public record WalletLedgerView(
        Long id,
        String type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        String bizNo,
        String orderNo,
        String remark,
        String createdAt
) {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static WalletLedgerView from(WalletLedger ledger) {
        return new WalletLedgerView(
                ledger.getId(),
                ledger.getType(),
                ledger.getAmount(),
                ledger.getBalanceAfter(),
                ledger.getBizNo(),
                ledger.getOrderNo(),
                ledger.getRemark(),
                ledger.getCreatedAt() == null ? null : ledger.getCreatedAt().format(TIME_FORMAT)
        );
    }
}
