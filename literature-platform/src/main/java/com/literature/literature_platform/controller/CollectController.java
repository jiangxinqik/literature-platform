package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.ArticleVO;
import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.service.CollectService;
import com.literature.literature_platform.util.CurrentUserUtil;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.Result;
import com.literature.literature_platform.util.LogAnnotation;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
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
        return CurrentUserUtil.getUserId(request, jwtUtil);
    }

    /**
     * 获取当前用户角色
     */
    private String getCurrentUserRole(HttpServletRequest request) {
        return CurrentUserUtil.getRole(request, jwtUtil);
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

        collectService.collect(userId, articleId);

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

        collectService.uncollect(userId, articleId);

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
     * 获取我的收藏列表（分页）
     */
    @GetMapping("/my-collects")
    public Result<PageResult<ArticleVO>> getMyCollects(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        if ("GUEST".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "游客没有收藏夹，请先注册登录");
        }

        PageResult<ArticleVO> page = collectService.getMyCollects(userId, pageNum, pageSize);
        return Result.success(page);
    }
}
