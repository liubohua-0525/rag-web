package com.liubohua0525.rag.support;

import com.liubohua0525.rag.common.exception.BusinessException;
import org.springframework.stereotype.Service;

/**
 * 替代 group 包中的 GroupMembershipService。
 * 无条件通过所有群组权限检查，只需 groupId > 0 即可。
 */
@Service
public class NoopGroupProvider {

    private final DefaultUserProvider defaultUserProvider;

    public NoopGroupProvider(DefaultUserProvider defaultUserProvider) {
        this.defaultUserProvider = defaultUserProvider;
    }

    public CurrentUser requireGroupReadable(Long groupId) {
        requireValidGroupId(groupId);
        return defaultUserProvider.getRequiredCurrentUser();
    }

    public CurrentUser requireGroupOwner(Long groupId) {
        requireValidGroupId(groupId);
        return defaultUserProvider.getRequiredCurrentUser();
    }

    public CurrentUser requireCurrentUserMember(Long groupId) {
        return requireGroupReadable(groupId);
    }

    private void requireValidGroupId(Long groupId) {
        if (groupId == null || groupId <= 0) {
            throw new BusinessException("groupId 非法");
        }
    }
}
