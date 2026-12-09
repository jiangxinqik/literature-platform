package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.*;
import com.literature.literature_platform.service.ArticleService;
import com.literature.literature_platform.util.CurrentUserUtil;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.Result;
import com.literature.literature_platform.util.LogAnnotation;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/article")
public class ArticleController {

    private final ArticleService articleService;
    private final JwtUtil jwtUtil;

    public ArticleController(ArticleService articleService, JwtUtil jwtUtil) {
        this.articleService = articleService;
        this.jwtUtil = jwtUtil;
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        return CurrentUserUtil.getUserId(request, jwtUtil);
    }

    private String getCurrentUserRole(HttpServletRequest request) {
        return CurrentUserUtil.getRole(request, jwtUtil);
    }

    private boolean isAuthorOrAdmin(String role) {
        return "AUTHOR".equals(role) || "ADMIN".equals(role);
    }

    @LogAnnotation(value = "发布作品", operation = "CREATE")
    @PostMapping("/create")
    public Result<ArticleVO> createArticle(@RequestBody ArticleCreateDTO dto, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String userRole = getCurrentUserRole(request);
        if (userId == null) return Result.fail(401, "请先登录");
        if (!isAuthorOrAdmin(userRole)) return Result.fail(403, "无权限发布作品");
        // 🆕 校验标题不能为空
        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            return Result.fail(400, "作品标题不能为空");
        }
        String authorName = "作者" + userId;
        ArticleVO vo = articleService.createArticle(dto, userId, authorName);
        return Result.success(vo);
    }

    @LogAnnotation(value = "保存草稿", operation = "CREATE")
    @PostMapping("/draft")
    public Result<ArticleVO> saveDraft(@RequestBody ArticleCreateDTO dto, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String userRole = getCurrentUserRole(request);
        if (userId == null) return Result.fail(401, "请先登录");
        if (!isAuthorOrAdmin(userRole)) return Result.fail(403, "无权限保存草稿");
        // 🆕 校验标题不能为空
        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            return Result.fail(400, "作品标题不能为空");
        }
        String authorName = "作者" + userId;
        ArticleVO vo = articleService.saveDraft(dto, userId, authorName);
        return Result.success(vo);
    }

    @LogAnnotation(value = "修改作品", operation = "UPDATE")
    @PutMapping("/update")
    public Result<ArticleVO> updateArticle(@RequestBody ArticleUpdateDTO dto, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String userRole = getCurrentUserRole(request);
        if (userId == null) return Result.fail(401, "请先登录");
        if (!isAuthorOrAdmin(userRole) && !"AUDITOR".equals(userRole)) {
            return Result.fail(403, "无权限修改作品");
        }
        ArticleVO vo = articleService.updateArticle(dto, userId, userRole);
        return Result.success(vo);
    }

    // 🆕 重新提交审核
    @PostMapping("/resubmit/{id}")
    public Result<?> resubmitArticle(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) return Result.fail(401, "请先登录");
        articleService.resubmitArticle(id, userId);
        return Result.success("已提交审核");
    }

    @LogAnnotation(value = "撤回作品", operation = "UPDATE")
    @PostMapping("/withdraw")
    public Result<String> withdrawArticle(@RequestParam Long articleId, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String userRole = getCurrentUserRole(request);
        if (userId == null) return Result.fail(401, "请先登录");
        if (!isAuthorOrAdmin(userRole) && !"AUDITOR".equals(userRole)) {
            return Result.fail(403, "无权限撤回作品");
        }
        articleService.withdrawArticle(articleId, userId, userRole);
        return Result.success("撤回成功");
    }

    @GetMapping("/list")
    public Result<PageResult<ArticleVO>> listArticles(ArticleListDTO dto, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String userRole = getCurrentUserRole(request);
        PageResult<ArticleVO> pageResult = articleService.listArticles(dto, userId, userRole);
        return Result.success(pageResult);
    }

    @GetMapping("/{id:[0-9]+}")
    public Result<ArticleVO> getArticleDetail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String userRole = getCurrentUserRole(request);
        ArticleVO vo = articleService.getArticleDetail(id, userId, userRole);
        return Result.success(vo);
    }

    @LogAnnotation(value = "设置作品可见范围", operation = "UPDATE")
    @PutMapping("/visibility")
    public Result<ArticleVO> setVisibility(@RequestBody ArticleVisibilityDTO dto, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String userRole = getCurrentUserRole(request);
        if (userId == null) return Result.fail(401, "请先登录");
        if (!isAuthorOrAdmin(userRole)) return Result.fail(403, "无权限设置可见范围");
        ArticleVO vo = articleService.setVisibility(dto, userId, userRole);
        return Result.success(vo);
    }

    @LogAnnotation(value = "修改连载状态", operation = "UPDATE")
    @PutMapping("/serial-status")
    public Result<ArticleVO> updateSerialStatus(@RequestBody ArticleUpdateDTO dto, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        String userRole = getCurrentUserRole(request);
        if (userId == null) return Result.fail(401, "请先登录");
        if (!isAuthorOrAdmin(userRole)) return Result.fail(403, "无权限修改连载状态");
        ArticleVO vo = articleService.updateSerialStatus(dto, userId, userRole);
        return Result.success(vo);
    }

    // 🆕 发布草稿（把状态改为已发布）
    @PostMapping("/publish/{id}")
    public Result<?> publishDraft(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        articleService.publishDraft(id, userId);
        return Result.success("发布成功");
    }

    // 🆕 作者主动下架作品（状态改为 4，待编辑）
    @PostMapping("/author/withdraw/{id}")
    public Result<?> authorWithdraw(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        articleService.authorWithdraw(id, userId);
        return Result.success("作品已下架，可在“我的作品”中查看");
    }

    // 🆕 回收站：查询当前作者已删除的作品
    @GetMapping("/recycle-bin")
    public Result<java.util.List<ArticleVO>> listDeletedArticles(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        return Result.success(articleService.listDeletedArticles(userId));
    }

    // 🆕 回收站：恢复作品
    @PostMapping("/restore/{id}")
    public Result<?> restoreArticle(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        articleService.restoreArticle(id, userId);
        return Result.success("作品已恢复");
    }

}