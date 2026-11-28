package com.literature.literature_platform.controller;

import com.literature.literature_platform.service.LikeService;
import com.literature.literature_platform.util.CurrentUserUtil;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.Result;
import com.literature.literature_platform.util.LogAnnotation;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/like")
public class LikeController {

    private final LikeService likeService;
    private final JwtUtil jwtUtil;

    public LikeController(LikeService likeService, JwtUtil jwtUtil) {
        this.likeService = likeService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        return CurrentUserUtil.getUserId(request, jwtUtil);
    }

    /**
     * 获取当前用户角色
     */
    private String getCurrentUserRole(HttpServletRequest request) {
        return CurrentUserUtil.getRole(request, jwtUtil);
    }

    /**
     * 点赞
     */
    @LogAnnotation(value = "点赞", operation = "LIKE")
    @PostMapping("/{articleId}")
    public Result<Map<String, Object>> like(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        if ("GUEST".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "游客不能点赞，请先注册登录");
        }

        likeService.like(userId, articleId);

        int count = likeService.getLikeCount(articleId);

        Map<String, Object> data = new HashMap<>();
        data.put("isLiked", true);
        data.put("likeCount", count);
        return Result.success(data);
    }

    /**
     * 取消点赞
     */
    @LogAnnotation(value = "取消点赞", operation = "LIKE")
    @DeleteMapping("/{articleId}")
    public Result<Map<String, Object>> unlike(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        if ("GUEST".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "游客不能取消点赞，请先注册登录");
        }

        likeService.unlike(userId, articleId);

        int count = likeService.getLikeCount(articleId);

        Map<String, Object> data = new HashMap<>();
        data.put("isLiked", false);
        data.put("likeCount", count);
        return Result.success(data);
    }

    /**
     * 查询点赞状态
     */
    @GetMapping("/status/{articleId}")
    public Result<Map<String, Object>> getLikeStatus(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        boolean isLiked = userId != null && likeService.isLiked(userId, articleId);
        int count = likeService.getLikeCount(articleId);

        Map<String, Object> data = new HashMap<>();
        data.put("isLiked", isLiked);
        data.put("likeCount", count);
        return Result.success(data);
    }
}
