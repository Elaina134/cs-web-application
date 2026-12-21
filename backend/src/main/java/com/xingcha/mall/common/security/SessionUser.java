package com.xingcha.mall.common.security;

import com.xingcha.mall.common.constants.SessionConstants;
import com.xingcha.mall.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * 读取当前登录用户。
 */
public final class SessionUser {

    private SessionUser() {
    }

    public static Long requireUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object userId = session == null ? null : session.getAttribute(SessionConstants.LOGIN_USER_ID);
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return (Long) userId;
    }
}
