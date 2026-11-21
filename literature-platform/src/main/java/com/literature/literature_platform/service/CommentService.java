package com.literature.literature_platform.service;

import com.literature.literature_platform.dto.CommentCreateDTO;
import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Comment;

public interface CommentService {

    /**
     * 发表评论/回复
     */
    Comment createComment(CommentCreateDTO dto, Long userId);

    /**
     * 🆕 分页获取某作品的顶级评论（含子评论，树形结构）
     */
    PageResult<Comment> getCommentsByArticleId(Long articleId, int page, int size);

    /**
     * 删除评论（逻辑删除）
     */
    boolean deleteComment(Long commentId, Long userId, String role, Long articleAuthorId);
}