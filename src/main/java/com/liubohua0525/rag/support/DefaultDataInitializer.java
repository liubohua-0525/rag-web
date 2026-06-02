package com.liubohua0525.rag.support;

import com.liubohua0525.rag.common.enums.SystemRole;
import com.liubohua0525.rag.common.enums.UserStatus;
import com.liubohua0525.rag.user.mapper.UserMapper;
import com.liubohua0525.rag.user.model.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 应用启动时确保默认用户存在。
 */
@Slf4j
@Component
public class DefaultDataInitializer implements ApplicationRunner {

    private final UserMapper userMapper;

    public DefaultDataInitializer(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        User existing = userMapper.selectById(1L);
        if (existing == null) {
            User defaultUser = new User();
            defaultUser.setId(1L);
            defaultUser.setUserCode("admin");
            defaultUser.setUsername("admin");
            defaultUser.setEmail("admin@rag-web.local");
            defaultUser.setDisplayName("Admin");
            defaultUser.setPasswordHash("$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy");
            defaultUser.setSystemRole(SystemRole.ADMIN);
            defaultUser.setStatus(UserStatus.ACTIVE);
            defaultUser.setMustChangePassword(false);
            defaultUser.setCreatedAt(LocalDateTime.now());
            defaultUser.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(defaultUser);
            log.info("[rag-web] Default user created — id=1, username=admin");
        } else {
            log.info("[rag-web] Default user already exists — id=1");
        }
    }
}
