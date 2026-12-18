package com.xingcha.mall.auth.service;

import com.xingcha.mall.auth.dto.LoginRequest;
import com.xingcha.mall.auth.dto.RegisterRequest;
import com.xingcha.mall.common.constants.SessionConstants;
import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.user.entity.User;
import com.xingcha.mall.user.mapper.UserMapper;
import com.xingcha.mall.wallet.service.WalletService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 顾客注册与登录认证。
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final WalletService walletService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserMapper userMapper, WalletService walletService, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.walletService = walletService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 公开注册只能产生 CUSTOMER；同一事务内创建钱包并发放 10 万初始余额。
     */
    @Transactional(rollbackFor = Exception.class)
    public User register(RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new BusinessException(400, "两次输入的密码不一致");
        }

        String username = request.username().trim();
        String email = request.email().trim();
        if (userMapper.findByUsername(username) != null) {
            throw new BusinessException(409, "用户名已被使用");
        }
        if (userMapper.findByEmail(email) != null) {
            throw new BusinessException(409, "邮箱已被使用");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setNickname(username);
        user.setRole(SessionConstants.ROLE_CUSTOMER);
        user.setStatus(1);

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            // 并发注册时由唯一索引兜底。
            throw new BusinessException(409, "用户名或邮箱已被使用");
        }

        walletService.openWallet(user.getId());
        return user;
    }

    public User authenticate(LoginRequest request) {
        String account = request.account().trim();
        User user = userMapper.findByUsername(account);
        if (user == null) {
            user = userMapper.findByEmail(account);
        }
        if (user == null
                || !Integer.valueOf(1).equals(user.getStatus())
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(401, "账号或密码错误");
        }
        return user;
    }
}
