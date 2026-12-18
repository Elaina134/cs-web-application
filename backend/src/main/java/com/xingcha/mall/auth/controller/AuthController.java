package com.xingcha.mall.auth.controller;

import com.xingcha.mall.auth.dto.LoginRequest;
import com.xingcha.mall.auth.dto.RegisterRequest;
import com.xingcha.mall.auth.service.AuthService;
import com.xingcha.mall.common.api.ApiResponse;
import com.xingcha.mall.common.constants.SessionConstants;
import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.user.entity.User;
import com.xingcha.mall.user.service.UserService;
import com.xingcha.mall.user.vo.UserView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 顾客/管理员注册、登录、注销和当前用户。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ApiResponse<UserView> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(UserView.from(authService.register(request)));
    }

    @PostMapping("/login")
    public ApiResponse<UserView> login(@Valid @RequestBody LoginRequest request,
                                       HttpServletRequest httpRequest) {
        User user = authService.authenticate(request);
        httpRequest.getSession(true);
        // 登录后更换 Session ID，防会话固定。
        httpRequest.changeSessionId();
        HttpSession session = httpRequest.getSession(false);
        session.setAttribute(SessionConstants.LOGIN_USER_ID, user.getId());
        session.setAttribute(SessionConstants.LOGIN_USERNAME, user.getUsername());
        session.setAttribute(SessionConstants.LOGIN_ROLE, user.getRole());
        return ApiResponse.ok(UserView.from(user));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    public ApiResponse<UserView> me(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session == null) {
            throw new BusinessException(401, "请先登录");
        }
        Object userId = session.getAttribute(SessionConstants.LOGIN_USER_ID);
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return ApiResponse.ok(UserView.from(userService.getById((Long) userId)));
    }
}
