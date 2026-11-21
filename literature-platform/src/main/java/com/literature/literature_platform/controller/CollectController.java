package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.ArticleVO;
import com.literature.literature_platform.service.CollectService;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.Result;
import com.literature.literature_platform.util.LogAnnotation;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/collect")
public class CollectController {

    private final CollectService collectService;
    private final JwtUtil jwtUtil;

    public CollectController(CollectService collectService, JwtUtil jwtUtil) {
        this.collectService = collectService;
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
     * 收藏
     */
    @LogAnnotation(value = "收藏作品", operation = "COLLECT")
    @PostMapping("/{articleId}")
    public Result<Map<String, Object>> collect(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        if ("GUEST".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "游客不能收藏，请先注册登录");
        }

        try {
            collectService.collect(userId, articleId);
        } catch (RuntimeException e) {
            if ("作品不存在".equals(e.getMessage())) {
                return Result.fail(404, "作品不存在");
            }
            return Result.fail(409, e.getMessage());
        }

        int count = collectService.getCollectCount(articleId);

        Map<String, Object> data = new HashMap<>();
        data.put("isCollected", true);
        data.put("collectCount", count);
        return Result.success(data);
    }

    /**
     * 取消收藏
     */
    @LogAnnotation(value = "取消收藏", operation = "COLLECT")
    @DeleteMapping("/{articleId}")
    public Result<Map<String, Object>> uncollect(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        if ("GUEST".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "游客不能取消收藏，请先注册登录");
        }

        try {
            collectService.uncollect(userId, articleId);
        } catch (RuntimeException e) {
            return Result.fail(409, e.getMessage());
        }

        int count = collectService.getCollectCount(articleId);

        Map<String, Object> data = new HashMap<>();
        data.put("isCollected", false);
        data.put("collectCount", count);
        return Result.success(data);
    }

    /**
     * 查询收藏状态
     */
    @GetMapping("/status/{articleId}")
    public Result<Map<String, Object>> getCollectStatus(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        boolean isCollected = userId != null && collectService.isCollected(userId, articleId);
        int count = collectService.getCollectCount(articleId);

        Map<String, Object> data = new HashMap<>();
        data.put("isCollected", isCollected);
        data.put("collectCount", count);
        return Result.success(data);
    }

    /**
     * 获取我的收藏列表
     */
    @GetMapping("/my-collects")
    public Result<List<ArticleVO>> getMyCollects(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        if ("GUEST".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "游客没有收藏夹，请先注册登录");
        }

        List<ArticleVO> list = collectService.getMyCollects(userId);
        return Result.success(list);
    }
}
