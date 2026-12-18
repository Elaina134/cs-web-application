package com.xingcha.mall.wallet.controller;

import com.xingcha.mall.common.api.ApiResponse;
import com.xingcha.mall.common.api.PageResult;
import com.xingcha.mall.common.constants.SessionConstants;
import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.wallet.dto.PayPasswordRequest;
import com.xingcha.mall.wallet.service.WalletService;
import com.xingcha.mall.wallet.vo.WalletLedgerView;
import com.xingcha.mall.wallet.vo.WalletView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 钱包余额与流水查询（支付功能后续实现）。
 */
@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public ApiResponse<WalletView> getWallet(HttpServletRequest httpRequest) {
        Long userId = currentUserId(httpRequest);
        return ApiResponse.ok(WalletView.from(walletService.getWallet(userId)));
    }

    @GetMapping("/ledger")
    public ApiResponse<PageResult<WalletLedgerView>> ledger(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest httpRequest) {
        Long userId = currentUserId(httpRequest);
        return ApiResponse.ok(walletService.listLedger(userId, page, size));
    }

    @PutMapping("/pay-password")
    public ApiResponse<Void> setPayPassword(@Valid @RequestBody PayPasswordRequest request,
                                            HttpServletRequest httpRequest) {
        Long userId = currentUserId(httpRequest);
        walletService.setPayPassword(userId, request);
        return ApiResponse.ok();
    }

    private Long currentUserId(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session == null) {
            throw new BusinessException(401, "请先登录");
        }
        Object userId = session.getAttribute(SessionConstants.LOGIN_USER_ID);
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return (Long) userId;
    }
}
