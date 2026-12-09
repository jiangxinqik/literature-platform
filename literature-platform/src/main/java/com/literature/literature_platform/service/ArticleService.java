package com.literature.literature_platform.service;

import com.literature.literature_platform.dto.*;

public interface ArticleService {

    ArticleVO createArticle(ArticleCreateDTO dto, Long authorId, String authorName);

    ArticleVO saveDraft(ArticleCreateDTO dto, Long authorId, String authorName);

    ArticleVO updateArticle(ArticleUpdateDTO dto, Long currentUserId, String currentUserRole);

    void withdrawArticle(Long articleId, Long currentUserId, String currentUserRole);

    PageResult<ArticleVO> listArticles(ArticleListDTO dto, Long currentUserId, String currentUserRole);

    ArticleVO getArticleDetail(Long articleId, Long currentUserId, String currentUserRole);

    ArticleVO setVisibility(ArticleVisibilityDTO dto, Long currentUserId, String currentUserRole);

    ArticleVO updateSerialStatus(ArticleUpdateDTO dto, Long currentUserId, String currentUserRole);

    ArticleVO createSerialArticle(ArticleCreateDTO dto, Long userId, String authorName);

    boolean isSerialArticle(Long articleId);

    // 🆕 重新提交审核（把状态从 4 改为 3）
    void resubmitArticle(Long articleId, Long currentUserId);

    void publishDraft(Long articleId, Long currentUserId);

    void authorWithdraw(Long articleId, Long currentUserId);

    // 🆕 回收站：查询当前作者已删除的作品
    java.util.List<ArticleVO> listDeletedArticles(Long currentUserId);

    // 🆕 回收站：恢复作品
    void restoreArticle(Long articleId, Long currentUserId);
}