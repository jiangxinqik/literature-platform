package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.exception.BusinessException;
import com.literature.literature_platform.dto.CommentCreateDTO;
import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Article;
import com.literature.literature_platform.entity.Comment;
import com.literature.literature_platform.entity.User;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.mapper.CommentMapper;
import com.literature.literature_platform.mapper.UserMapper;
import com.literature.literature_platform.service.CommentService;
import com.literature.literature_platform.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    @Transactional
    public Comment createComment(CommentCreateDTO dto, Long userId) {
        // 🆕 校验文章是否存在（评论前先查，避免文章不存在时产生脏数据或 NPE）
        Article article = articleMapper.findById(dto.getArticleId());
        if (article == null) {
            throw new BusinessException(404, "作品不存在");
        }

        Comment comment = new Comment();
        comment.setArticleId(dto.getArticleId());
        comment.setUserId(userId);
        comment.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        comment.setReplyToUserId(dto.getReplyToUserId());
        comment.setContent(dto.getContent());
        comment.setStatus(1);
        comment.setLikeCount(0);

        commentMapper.insert(comment);

        if (dto.getArticleId() != null) {
            articleMapper.incrementCommentCount(dto.getArticleId());
        }

        // ===== 发送通知 =====
        User commentUser = userMapper.findById(userId);
        String userName = commentUser.getNickname() != null ? commentUser.getNickname() : commentUser.getUsername();

        if (dto.getParentId() == null || dto.getParentId() == 0) {
            if (!userId.equals(article.getAuthorId())) {
                // 🆕 修改：这里传的是 comment.getId() (评论ID)，而不是 article.getId()
                notificationService.sendCommentNotification(
                        article.getAuthorId(),
                        comment.getId(),
                        article.getTitle(),
                        userId,
                        userName,
                        dto.getContent()
                );
            }
        } else {
            Comment parentComment = commentMapper.selectById(dto.getParentId());
            if (parentComment != null && !userId.equals(parentComment.getUserId())) {
                // 🆕 修改：这里传的是 comment.getId() (评论ID)
                notificationService.sendReplyNotification(
                        parentComment.getUserId(),
                        comment.getId(),
                        userId,
                        userName,
                        dto.getContent()
                );
            }
        }

        return comment;
    }

    @Override
    public PageResult<Comment> getCommentsByArticleId(Long articleId, int page, int size) {
        int offset = (page - 1) * size;
        List<Comment> topComments = commentMapper.selectTopLevelByPage(articleId, offset, size);

        if (topComments.isEmpty()) {
            long total = commentMapper.countTopLevel(articleId);
            return new PageResult<>(total, page, size, new ArrayList<>());
        }

        List<Comment> allComments = commentMapper.selectAllByArticleId(articleId);

        Map<Long, Comment> commentMap = new HashMap<>();
        for (Comment c : allComments) {
            c.setChildren(new ArrayList<>());
            commentMap.put(c.getId(), c);
        }

        for (Comment c : allComments) {
            Long parentId = c.getParentId();
            if (parentId != null && parentId != 0) {
                Comment parent = commentMap.get(parentId);
                if (parent != null) {
                    parent.getChildren().add(c);
                }
            }
        }

        List<Comment> result = new ArrayList<>();
        for (Comment top : topComments) {
            Comment fullTop = commentMap.get(top.getId());
            if (fullTop != null) {
                result.add(fullTop);
            } else {
                result.add(top);
            }
        }

        long total = commentMapper.countTopLevel(articleId);
        return new PageResult<>(total, page, size, result);
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId, Long userId, String role) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getStatus() == 0) {
            throw new BusinessException(404, "评论不存在或已被删除");
        }
        if ("GUEST".equals(role)) {
            throw new BusinessException(403, "游客不能删除评论，请先注册登录");
        }

        boolean isAdmin = "ADMIN".equals(role);
        boolean isCommentAuthor = comment.getUserId() != null && comment.getUserId().equals(userId);
        Article article = articleMapper.findById(comment.getArticleId());
        boolean isArticleAuthor = article != null && article.getAuthorId() != null
                && article.getAuthorId().equals(userId);

        if (!isAdmin && !isCommentAuthor && !isArticleAuthor) {
            throw new BusinessException(403, "无权限删除此评论");
        }
        // 作者可以管理自己作品下的普通评论，但不能删除管理员或审核员的评论
        if (isArticleAuthor && !isAdmin && !isCommentAuthor) {
            User commentUser = userMapper.findById(comment.getUserId());
            String commentUserRole = commentUser != null ? commentUser.getRole() : null;
            if ("ADMIN".equals(commentUserRole) || "AUDITOR".equals(commentUserRole)) {
                throw new BusinessException(403, "无权删除管理员或审核员的评论");
            }
        }

        commentMapper.deleteById(commentId);
        articleMapper.decrementCommentCount(comment.getArticleId());
    }
}