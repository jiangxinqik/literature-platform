package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.CommentCreateDTO;
import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Article;
import com.literature.literature_platform.entity.Comment;
import com.literature.literature_platform.entity.User;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.mapper.CommentMapper;
import com.literature.literature_platform.mapper.UserMapper;
import com.literature.literature_platform.service.CommentService;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.Result;
import com.literature.literature_platform.util.LogAnnotation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @LogAnnotation(value = "发表评论", operation = "COMMENT")
    @PostMapping("/create")
    public Result<?> createComment(
            @RequestHeader(value = "Authorization", required = false) String token,
            @Valid @RequestBody CommentCreateDTO dto) {

        if (token == null || token.isEmpty() || !token.startsWith("Bearer ")) {
            return Result.fail(401, "请先登录");
        }

        Long userId = jwtUtil.getUserId(token.replace("Bearer ", ""));
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }

        // 🆕 游客（GUEST）禁止评论，不能只依赖前端拦截
        String commentRole = jwtUtil.getRole(token.replace("Bearer ", ""));
        if ("GUEST".equals(commentRole)) {
            return Result.fail(403, "游客不能评论，请先注册登录");
        }

        // 🆕 捕获"作品不存在"异常，返回 404 而非 500
        try {
            Comment comment = commentService.createComment(dto, userId);
            return Result.success(comment);
        } catch (RuntimeException e) {
            if ("作品不存在".equals(e.getMessage())) {
                return Result.fail(404, "作品不存在");
            }
            throw e;
        }
    }

    @GetMapping("/list/{articleId}")
    public Result<PageResult<Comment>> getComments(
            @PathVariable Long articleId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<Comment> result = commentService.getCommentsByArticleId(articleId, page, size);
        return Result.success(result);
    }

    /**
     * 🆕 校验评论是否存在（供前端消息通知点击时拦截）
     * 返回 true/false，同时如果存在，顺便把 articleId 给前端
     */
    @GetMapping("/check/{id}")
    public Result<Map<String, Object>> checkCommentExists(@PathVariable Long id) {
        Comment comment = commentMapper.selectById(id);
        Map<String, Object> data = new HashMap<>();
        if (comment == null || comment.getStatus() == 0) {
            data.put("exists", false);
        } else {
            data.put("exists", true);
            data.put("articleId", comment.getArticleId()); // 🆕 顺便把文章ID返给前端
        }
        return Result.success(data);
    }

    @LogAnnotation(value = "删除评论", operation = "DELETE")
    @DeleteMapping("/delete/{commentId}")
    public Result<?> deleteComment(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable Long commentId) {

        if (token == null || token.isEmpty() || !token.startsWith("Bearer ")) {
            return Result.fail(401, "请先登录");
        }

        Long userId = jwtUtil.getUserId(token.replace("Bearer ", ""));
        String role = jwtUtil.getRole(token.replace("Bearer ", ""));
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        if ("GUEST".equals(role)) {
            return Result.fail(403, "游客不能删除评论，请先注册登录");
        }

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getStatus() == 0) {
            return Result.fail(404, "评论不存在或已被删除");
        }

        Long commentUserId = comment.getUserId();

        Article article = articleMapper.findById(comment.getArticleId());
        Long articleAuthorId = (article != null) ? article.getAuthorId() : null;

        boolean isAdmin = "ADMIN".equals(role);
        boolean isCommentAuthor = commentUserId != null && commentUserId.equals(userId);
        boolean isArticleAuthor = articleAuthorId != null && articleAuthorId.equals(userId);

        if (isAdmin) {
            commentMapper.deleteById(commentId);
            articleMapper.decrementCommentCount(comment.getArticleId());
            return Result.success("评论删除成功");
        }

        if (isCommentAuthor) {
            commentMapper.deleteById(commentId);
            articleMapper.decrementCommentCount(comment.getArticleId());
            return Result.success("评论删除成功");
        }

        if (isArticleAuthor) {
            String commentUserRole = getUserRoleById(commentUserId);
            if ("ADMIN".equals(commentUserRole) || "AUDITOR".equals(commentUserRole)) {
                return Result.fail(403, "无权删除管理员或审核员的评论");
            }
            commentMapper.deleteById(commentId);
            articleMapper.decrementCommentCount(comment.getArticleId());
            return Result.success("评论删除成功");
        }

        return Result.fail(403, "无权限删除此评论");
    }

    private String getUserRoleById(Long userId) {
        if (userId == null) {
            return null;
        }
        User user = userMapper.findById(userId);
        return user != null ? user.getRole() : null;
    }
}