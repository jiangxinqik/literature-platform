package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.CommentCreateDTO;
import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Comment;
import com.literature.literature_platform.mapper.CommentMapper;
import com.literature.literature_platform.service.CommentService;
import com.literature.literature_platform.util.CurrentUserUtil;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.Result;
import com.literature.literature_platform.util.LogAnnotation;
import jakarta.servlet.http.HttpServletRequest;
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
    private JwtUtil jwtUtil;

    @LogAnnotation(value = "发表评论", operation = "COMMENT")
    @PostMapping("/create")
    public Result<?> createComment(@Valid @RequestBody CommentCreateDTO dto, HttpServletRequest request) {
        Long userId = CurrentUserUtil.getUserId(request, jwtUtil);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }

        // 🆕 游客（GUEST）禁止评论，不能只依赖前端拦截
        String commentRole = CurrentUserUtil.getRole(request, jwtUtil);
        if ("GUEST".equals(commentRole)) {
            return Result.fail(403, "游客不能评论，请先注册登录");
        }

        Comment comment = commentService.createComment(dto, userId);
        return Result.success(comment);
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
    public Result<?> deleteComment(@PathVariable Long commentId, HttpServletRequest request) {
        Long userId = CurrentUserUtil.getUserId(request, jwtUtil);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        String role = CurrentUserUtil.getRole(request, jwtUtil);
        commentService.deleteComment(commentId, userId, role);
        return Result.success("评论删除成功", null);
    }
}