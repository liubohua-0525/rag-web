package com.liubohua0525.rag.support;

import com.liubohua0525.rag.common.enums.SystemRole;

/**
 * 当前用户记录，替代 auth 包中的 CurrentUserService.CurrentUser。
 */
public record CurrentUser(
        Long userId,
        String userCode,
        String displayName,
        SystemRole systemRole,
        boolean mustChangePassword
) {
    /** 硬编码默认用户，所有请求使用此身份 */
    public static final CurrentUser DEFAULT = new CurrentUser(
            1L, "default", "Default User", SystemRole.ADMIN, false
    );

    /** 转换为 AuthenticatedUser（用于 UserContext） */
    public com.liubohua0525.rag.common.security.AuthenticatedUser toAuthenticatedUser() {
        return new com.liubohua0525.rag.common.security.AuthenticatedUser(
                userId, userCode, displayName, systemRole, mustChangePassword
        );
    }
}
