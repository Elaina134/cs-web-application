package com.xingcha.mall.user.service;

import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.user.dto.ChangePasswordRequest;
import com.xingcha.mall.user.dto.UpdateProfileRequest;
import com.xingcha.mall.user.entity.User;
import com.xingcha.mall.user.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 个人资料与登录密码修改。
 */
@Service
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public User getById(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    public User updateProfile(Long userId, UpdateProfileRequest request) {
        userMapper.updateProfile(userId, normalize(request.nickname()), normalize(request.phone()));
        return getById(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, ChangePasswordRequest request) {
        if (!request.newPassword().equals(request.confirmNewPassword())) {
            throw new BusinessException(400, "两次输入的新密码不一致");
        }
        User user = getById(userId);
        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw new BusinessException(400, "原密码不正确");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(request.newPassword()));
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
