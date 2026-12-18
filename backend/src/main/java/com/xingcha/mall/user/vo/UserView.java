package com.xingcha.mall.user.vo;

import com.xingcha.mall.user.entity.User;

import java.time.format.DateTimeFormatter;

/**
 * 对外返回的用户信息，不包含密码哈希。
 */
public record UserView(
        Long id,
        String username,
        String email,
        String nickname,
        String phone,
        String role,
        String createdAt
) {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static UserView from(User user) {
        return new UserView(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getNickname(),
                user.getPhone(),
                user.getRole(),
                user.getCreatedAt() == null ? null : user.getCreatedAt().format(TIME_FORMAT)
        );
    }
}
