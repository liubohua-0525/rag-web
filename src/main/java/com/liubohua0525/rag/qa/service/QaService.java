package com.liubohua0525.rag.qa.service;

import com.liubohua0525.rag.support.NoopGroupProvider;
import com.liubohua0525.rag.qa.model.dto.AskQuestionRequest;
import com.liubohua0525.rag.qa.model.vo.AskQuestionResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

/**
 * 知识问答入口服务。
 * <p>
 * 负责权限校验和问答流程编排：
 * 先校验用户权限，再委托 {@link QaChatService} 执行检索和回答生成。
 * </p>
 */
@Service
public class QaService {

    private final NoopGroupProvider noopGroupProvider;
    private final QaChatService qaChatService;

    public QaService(NoopGroupProvider noopGroupProvider, QaChatService qaChatService) {
        this.noopGroupProvider = noopGroupProvider;
        this.qaChatService = qaChatService;
    }

    /**
     * 处理用户提问请求。
     *
     * @param request            HTTP 请求对象
     * @param askQuestionRequest 问答请求，包含群组 ID 和问题文本
     * @return 问答响应
     */
    public AskQuestionResponse ask(HttpServletRequest request, AskQuestionRequest askQuestionRequest) {
        Long groupId = askQuestionRequest.getGroupId();
        noopGroupProvider.requireGroupReadable(groupId);
        return qaChatService.ask(groupId, askQuestionRequest.getQuestion());
    }

    /**
     * 处理流式用户提问请求（SSE）。
     *
     * @param request            HTTP 请求对象
     * @param askQuestionRequest 问答请求
     * @return 流式问答上下文
     */
    public QaChatService.StreamContext askStream(HttpServletRequest request, AskQuestionRequest askQuestionRequest) {
        Long groupId = askQuestionRequest.getGroupId();
        noopGroupProvider.requireGroupReadable(groupId);
        return qaChatService.askStream(groupId, askQuestionRequest.getQuestion());
    }
}
