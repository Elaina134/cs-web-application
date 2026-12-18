package com.xingcha.mall.user.controller;

import com.xingcha.mall.common.api.ApiResponse;
import com.xingcha.mall.common.constants.SessionConstants;
import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.user.dto.ChangePasswordRequest;
import com.xingcha.mall.user.dto.UpdateProfileRequest;
import com.xingcha.mall.user.entity.User;
import com.xingcha.mall.user.service.UserService;
import com.xingcha.mall.user.vo.UserView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 当前登录用户的个人资料与密码。
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ApiResponse<UserView> me(HttpServletRequest httpRequest) {
        Long userId = currentUserId(httpRequest);
        return ApiResponse.ok(UserView.from(userService.getById(userId)));
    }

    @PutMapping("/me")
    public ApiResponse<UserView> updateProfile(@Valid @RequestBody UpdateProfileRequest request,
                                               HttpServletRequest httpRequest) {
        Long userId = currentUserId(httpRequest);
        User user = userService.updateProfile(userId, request);
        return ApiResponse.ok(UserView.from(user));
    }

    @PutMapping("/me/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                            HttpServletRequest httpRequest) {
        Long userId = currentUserId(httpRequest);
        userService.changePassword(userId, request);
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
