package com.liubohua0525.rag.document.service;

import com.liubohua0525.rag.support.CurrentUser;
import com.liubohua0525.rag.support.DefaultUserProvider;
import com.liubohua0525.rag.common.enums.DocumentStatus;
import com.liubohua0525.rag.common.exception.BusinessException;
import com.liubohua0525.rag.document.mapper.DocumentMapper;
import com.liubohua0525.rag.document.model.dto.DocumentQuery;
import com.liubohua0525.rag.document.model.vo.DocumentListItemVO;
import com.liubohua0525.rag.support.NoopGroupProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 文档查询服务。
 */
@Service
public class DocumentQueryService {

    private final DocumentMapper documentMapper;
    private final NoopGroupProvider noopGroupProvider;
    private final DefaultUserProvider defaultUserProvider;

    public DocumentQueryService(DocumentMapper documentMapper,
                                NoopGroupProvider noopGroupProvider,
                                DefaultUserProvider defaultUserProvider) {
        this.documentMapper = documentMapper;
        this.noopGroupProvider = noopGroupProvider;
        this.defaultUserProvider = defaultUserProvider;
    }

    /** 查询文档列表，按查询条件筛选当前用户有权查看的文档 */
    public List<DocumentListItemVO> listDocuments(DocumentQuery query) {
        DocumentQuery validatedQuery = normalizeQuery(query);
        return documentMapper.selectReadableDocuments(validatedQuery);
    }

    private DocumentQuery normalizeQuery(DocumentQuery query) {
        DocumentQuery safeQuery = query == null ? new DocumentQuery() : query;
        CurrentUser currentUser = defaultUserProvider.requireBusinessUser();
        safeQuery.setCurrentUserId(currentUser.userId());
        if (safeQuery.getGroupId() != null) {
            requireGroupId(safeQuery.getGroupId());
            noopGroupProvider.requireGroupReadable(safeQuery.getGroupId());
        }
        if (safeQuery.getUploaderUserId() != null && safeQuery.getUploaderUserId() <= 0) {
            throw new BusinessException("uploaderUserId 非法");
        }
        if (safeQuery.getUploadedFrom() != null
                && safeQuery.getUploadedTo() != null
                && safeQuery.getUploadedFrom().isAfter(safeQuery.getUploadedTo())) {
            throw new BusinessException("uploadedFrom 不能晚于 uploadedTo");
        }
        if (StringUtils.hasText(safeQuery.getGroupRelation())) {
            safeQuery.setGroupRelation(normalizeGroupRelation(safeQuery.getGroupRelation()));
        }
        if (StringUtils.hasText(safeQuery.getStatus())) {
            safeQuery.setStatus(normalizeStatus(safeQuery.getStatus()));
        }
        if (StringUtils.hasText(safeQuery.getFileName())) {
            safeQuery.setFileName(safeQuery.getFileName().trim());
        }
        return safeQuery;
    }

    private String normalizeGroupRelation(String groupRelation) {
        String normalized = groupRelation.trim().toUpperCase();
        return switch (normalized) {
            case "OWNER", "OWNED" -> "OWNED";
            case "MEMBER", "JOINED" -> "JOINED";
            default -> throw new BusinessException("groupRelation 非法");
        };
    }

    private String normalizeStatus(String status) {
        try {
            return DocumentStatus.valueOf(status.trim().toUpperCase()).name();
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("status 非法");
        }
    }

    private void requireGroupId(Long groupId) {
        if (groupId == null || groupId <= 0) {
            throw new BusinessException("groupId 非法");
        }
    }
}
