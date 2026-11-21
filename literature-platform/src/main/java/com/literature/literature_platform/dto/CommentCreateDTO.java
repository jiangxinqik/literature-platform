package com.literature.literature_platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CommentCreateDTO {

    @NotNull(message = "作品ID不能为空")
    private Long articleId;

    private Long parentId = 0L;  // 默认为顶级评论

    private Long replyToUserId;  // 回复给谁（可选）

    @NotBlank(message = "评论内容不能为空")
    private String content;

    // ========== getter/setter ==========
    public Long getArticleId() { return articleId; }
    public void setArticleId(Long articleId) { this.articleId = articleId; }

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }

    public Long getReplyToUserId() { return replyToUserId; }
    public void setReplyToUserId(Long replyToUserId) { this.replyToUserId = replyToUserId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}