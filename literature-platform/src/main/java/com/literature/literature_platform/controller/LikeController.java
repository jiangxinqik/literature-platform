package com.literature.literature_platform.controller;

import com.literature.literature_platform.service.LikeService;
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
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                return jwtUtil.getUserId(token);
            }
        } catch (Exception e) {
            System.out.println("获取用户ID失败");
        }
        return null;
    }

    /**
     * 获取当前用户角色
     */
    private String getCurrentUserRole(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                return jwtUtil.getRole(token);
            }
        } catch (Exception e) {
            System.out.println("获取用户角色失败");
        }
        return null;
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

        try {
            likeService.like(userId, articleId);
        } catch (RuntimeException e) {
            if ("作品不存在".equals(e.getMessage())) {
                return Result.fail(404, "作品不存在");
            }
            return Result.fail(409, e.getMessage());
        }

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

        try {
            likeService.unlike(userId, articleId);
        } catch (RuntimeException e) {
            return Result.fail(409, e.getMessage());
        }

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
