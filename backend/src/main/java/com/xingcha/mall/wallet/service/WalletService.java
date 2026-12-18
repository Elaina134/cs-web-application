package com.xingcha.mall.wallet.service;

import com.xingcha.mall.common.api.PageResult;
import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.wallet.dto.PayPasswordRequest;
import com.xingcha.mall.wallet.entity.Wallet;
import com.xingcha.mall.wallet.entity.WalletLedger;
import com.xingcha.mall.wallet.mapper.WalletLedgerMapper;
import com.xingcha.mall.wallet.mapper.WalletMapper;
import com.xingcha.mall.wallet.vo.WalletLedgerView;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 钱包开户、余额、流水与支付密码。
 */
@Service
public class WalletService {

    private static final BigDecimal INITIAL_BALANCE = new BigDecimal("100000.00");
    private static final int MAX_PAGE_SIZE = 50;

    private final WalletMapper walletMapper;
    private final WalletLedgerMapper walletLedgerMapper;
    private final PasswordEncoder passwordEncoder;

    public WalletService(WalletMapper walletMapper, WalletLedgerMapper walletLedgerMapper,
                         PasswordEncoder passwordEncoder) {
        this.walletMapper = walletMapper;
        this.walletLedgerMapper = walletLedgerMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 注册时开户：余额 100000.00，并写入一条 INIT_GRANT 流水。
     */
    @Transactional(rollbackFor = Exception.class)
    public Wallet openWallet(Long userId) {
        Wallet existing = walletMapper.findByUserId(userId);
        if (existing != null) {
            return existing;
        }

        Wallet wallet = new Wallet();
        wallet.setUserId(userId);
        wallet.setBalance(INITIAL_BALANCE);
        walletMapper.insert(wallet);

        WalletLedger ledger = new WalletLedger();
        ledger.setUserId(userId);
        ledger.setType("INIT_GRANT");
        ledger.setAmount(INITIAL_BALANCE);
        ledger.setBalanceAfter(INITIAL_BALANCE);
        ledger.setBizNo("INIT-" + userId);
        ledger.setRemark("新用户注册赠送");
        walletLedgerMapper.insert(ledger);
        return wallet;
    }

    public Wallet getWallet(Long userId) {
        Wallet wallet = walletMapper.findByUserId(userId);
        if (wallet == null) {
            throw new BusinessException(404, "钱包不存在");
        }
        return wallet;
    }

    public PageResult<WalletLedgerView> listLedger(Long userId, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        long total = walletLedgerMapper.countByUserId(userId);
        if (total == 0) {
            return new PageResult<>(List.of(), 0, safePage, safeSize);
        }
        List<WalletLedgerView> list = walletLedgerMapper
                .findPageByUserId(userId, (safePage - 1) * safeSize, safeSize)
                .stream()
                .map(WalletLedgerView::from)
                .toList();
        return new PageResult<>(list, total, safePage, safeSize);
    }

    /**
     * 首次设置或修改支付密码：6 位数字，BCrypt 存储。
     * 已设置时要求校验旧支付密码；忘记重置属于 P1，本次不实现。
     */
    @Transactional(rollbackFor = Exception.class)
    public void setPayPassword(Long userId, PayPasswordRequest request) {
        if (!request.newPayPassword().equals(request.confirmPayPassword())) {
            throw new BusinessException(400, "两次输入的支付密码不一致");
        }
        Wallet wallet = getWallet(userId);
        String oldHash = wallet.getPayPasswordHash();
        if (oldHash != null && !oldHash.isBlank()) {
            if (request.oldPayPassword() == null
                    || request.oldPayPassword().isBlank()
                    || !passwordEncoder.matches(request.oldPayPassword(), oldHash)) {
                throw new BusinessException(400, "原支付密码不正确");
            }
        }
        walletMapper.updatePayPassword(userId, passwordEncoder.encode(request.newPayPassword()));
    }
}
