package com.liubohua0525.rag.support;

import com.liubohua0525.rag.common.security.AuthenticatedUser;
import com.liubohua0525.rag.common.security.UserContext;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 替代 auth 包中的 JwtAuthenticationFilter。
 * 每次请求自动注入默认认证用户，无需 JWT 令牌解析。
 * 兼容 AssistantChatController 的 SSE ThreadLocal 传递机制。
 */
@Component
public class UserContextFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        UserContext.set(CurrentUser.DEFAULT.toAuthenticatedUser());
        try {
            chain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }
}
