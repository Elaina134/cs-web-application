package com.xingcha.mall.config;

import com.xingcha.mall.common.constants.SessionConstants;
import com.xingcha.mall.user.entity.User;
import com.xingcha.mall.user.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 通过环境变量 ADMIN_USERNAME / ADMIN_PASSWORD 初始化一个管理员账号。
 *
 * <p>不开放管理员自助注册；未配置环境变量时跳过。管理员不创建钱包。</p>
 */
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final MallProperties properties;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AdminInitializer(MallProperties properties, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.properties = properties;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        String username = properties.getAdminUsername();
        String password = properties.getAdminPassword();
        if (isBlank(username) || isBlank(password)) {
            return;
        }

        try {
            if (userMapper.findByUsername(username) != null) {
                log.info("管理员账号已存在，跳过初始化：{}", username);
                return;
            }
            User admin = new User();
            admin.setUsername(username);
            admin.setEmail(username + "@xingcha.local");
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setNickname("管理员");
            admin.setRole(SessionConstants.ROLE_ADMIN);
            admin.setStatus(1);
            userMapper.insert(admin);
            log.info("已初始化管理员账号：{}", username);
        } catch (Exception ex) {
            // 数据库暂不可用或初始化失败时不阻断应用启动。
            log.warn("管理员账号初始化失败（可稍后重试或手动处理）：{}", ex.getMessage());
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
