package com.xingcha.mall.user.dto;

import jakarta.validation.constraints.Size;

/**
 * 修改个人资料请求。
 */
public record UpdateProfileRequest(
        @Size(max = 32, message = "昵称长度不能超过 32 位") String nickname,
        @Size(max = 20, message = "手机号长度不能超过 20 位") String phone
) {
}
