package com.liubohua0525.rag.support;

import org.springframework.stereotype.Service;

/**
 * 替代 auth 包中的 CurrentUserService。
 * 无需认证，所有请求均返回硬编码默认用户。
 */
@Service
public class DefaultUserProvider {

    public CurrentUser getRequiredCurrentUser() {
        return CurrentUser.DEFAULT;
    }

    /**
     * 与原始 CurrentUserService 不同，此处忽略 HttpServletRequest 参数。
     */
    public CurrentUser getRequiredCurrentUser(jakarta.servlet.http.HttpServletRequest request) {
        return CurrentUser.DEFAULT;
    }

    public CurrentUser requireBusinessUser() {
        return CurrentUser.DEFAULT;
    }

    public CurrentUser requireSystemAdmin() {
        return CurrentUser.DEFAULT;
    }
}
