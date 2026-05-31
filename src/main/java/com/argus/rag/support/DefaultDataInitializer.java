package com.argus.rag.support;

import com.argus.rag.common.enums.GroupRole;
import com.argus.rag.common.enums.GroupStatus;
import com.argus.rag.common.enums.SystemRole;
import com.argus.rag.common.enums.UserStatus;
import com.argus.rag.group.mapper.GroupMembershipMapper;
import com.argus.rag.group.model.entity.Group;
import com.argus.rag.user.mapper.UserMapper;
import com.argus.rag.user.model.entity.User;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 应用启动时确保默认用户（id=1）和默认群组（id=1）存在。
 */
@Slf4j
@Component
public class DefaultDataInitializer implements ApplicationRunner {

    private final UserMapper userMapper;
    private final GroupMembershipMapper groupMembershipMapper;

    public DefaultDataInitializer(UserMapper userMapper, GroupMembershipMapper groupMembershipMapper) {
        this.userMapper = userMapper;
        this.groupMembershipMapper = groupMembershipMapper;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensureDefaultUser();
        ensureDefaultGroup();
    }

    private void ensureDefaultUser() {
        User existing = userMapper.selectById(1L);
        if (existing == null) {
            User defaultUser = new User();
            defaultUser.setId(1L);
            defaultUser.setUserCode("default");
            defaultUser.setUsername("default");
            defaultUser.setEmail("default@argus.local");
            defaultUser.setDisplayName("Default User");
            defaultUser.setPasswordHash("$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy");
            defaultUser.setSystemRole(SystemRole.ADMIN);
            defaultUser.setStatus(UserStatus.ACTIVE);
            defaultUser.setMustChangePassword(false);
            defaultUser.setCreatedAt(LocalDateTime.now());
            defaultUser.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(defaultUser);
            log.info("[rag-core] Default user created — id=1, username=default");
        } else {
            log.info("[rag-core] Default user already exists — id=1");
        }
    }

    private static final String DEFAULT_GROUP_CODE = "default-group";

    private void ensureDefaultGroup() {
        // Check by group_code rather than id (which varies due to auto-increment)
        var existing = groupMembershipMapper.selectList(
                new LambdaQueryWrapper<Group>()
                        .eq(Group::getGroupCode, DEFAULT_GROUP_CODE)
                        .last("limit 1")
        );
        if (existing == null || existing.isEmpty()) {
            Long groupId = groupMembershipMapper.insertGroupReturningId(
                    DEFAULT_GROUP_CODE,
                    "默认知识库",
                    "默认知识库（rag-core 自动创建）",
                    1L,
                    GroupStatus.ACTIVE.name()
            );
            groupMembershipMapper.insertMembership(groupId, 1L, GroupRole.OWNER.name());
            log.info("[rag-core] Default group created — id={}, code={}", groupId, DEFAULT_GROUP_CODE);
        } else {
            Long groupId = existing.get(0).getId();
            log.info("[rag-core] Default group already exists — id={}, code={}", groupId, DEFAULT_GROUP_CODE);
            try {
                groupMembershipMapper.insertMembership(groupId, 1L, GroupRole.OWNER.name());
            } catch (Exception ignored) {
                // membership already exists (UNIQUE constraint)
            }
        }
    }
}
