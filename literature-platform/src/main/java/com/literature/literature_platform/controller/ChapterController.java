package com.literature.literature_platform.controller;

import com.literature.literature_platform.entity.Article;
import com.literature.literature_platform.entity.Chapter;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.service.ChapterService;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.LogAnnotation;
import com.literature.literature_platform.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 章节管理 Controller
 */
@RestController
@RequestMapping("/api/chapter")
public class ChapterController {

    @Autowired
    private ChapterService chapterService;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private JwtUtil jwtUtil;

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
     * 🆕 校验当前用户是否有权操作该章节（作者本人或管理员）
     */
    private boolean canOperateChapter(Chapter chapter, Long userId, String role) {
        if (chapter == null || chapter.getArticleId() == null) {
            return false;
        }
        if ("ADMIN".equals(role)) {
            return true;
        }
        Article article = articleMapper.findById(chapter.getArticleId());
        if (article == null) {
            return false;
        }
        return article.getAuthorId() != null && article.getAuthorId().equals(userId);
    }

    /**
     * 发布章节
     */
    @LogAnnotation(value = "发布章节", operation = "CREATE")
    @PostMapping("/add")
    public Result<Chapter> addChapter(@RequestBody Chapter chapter, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        // 🆕 校验当前用户是否为该作品的作者（或管理员）
        String role = getCurrentUserRole(request);
        if (!"ADMIN".equals(role)) {
            if (chapter.getArticleId() == null) {
                return Result.fail(400, "缺少作品ID");
            }
            Article article = articleMapper.findById(chapter.getArticleId());
            if (article == null) {
                return Result.fail(404, "作品不存在");
            }
            if (article.getAuthorId() == null || !article.getAuthorId().equals(userId)) {
                return Result.fail(403, "只有作品作者才能发布章节");
            }
        }
        Chapter result = chapterService.addChapter(chapter);
        return Result.success(result);
    }

    /**
     * 获取某作品的所有章节
     */
    @GetMapping("/list/{articleId}")
    public Result<List<Chapter>> getChapters(@PathVariable Long articleId) {
        List<Chapter> chapters = chapterService.getChaptersByArticleId(articleId);
        return Result.success(chapters);
    }

    /**
     * 获取章节详情
     */
    @GetMapping("/{id}")
    public Result<Chapter> getChapterById(@PathVariable Long id) {
        Chapter chapter = chapterService.getChapterById(id);
        if (chapter == null) {
            return Result.fail(404, "章节不存在");
        }
        return Result.success(chapter);
    }

    /**
     * 获取某作品的最新章节
     */
    @GetMapping("/latest/{articleId}")
    public Result<Chapter> getLatestChapter(@PathVariable Long articleId) {
        Chapter chapter = chapterService.getLatestChapter(articleId);
        return Result.success(chapter);
    }

    /**
     * 更新章节
     */
    @LogAnnotation(value = "更新章节", operation = "UPDATE")
    @PutMapping("/update")
    public Result<Chapter> updateChapter(@RequestBody Chapter chapter, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        String role = getCurrentUserRole(request);
        // 🆕 校验章节归属
        Chapter existing = chapterService.getChapterById(chapter.getId());
        if (existing == null) {
            return Result.fail(404, "章节不存在");
        }
        if (!canOperateChapter(existing, userId, role)) {
            return Result.fail(403, "只有作品作者才能修改章节");
        }
        Chapter result = chapterService.updateChapter(chapter);
        return Result.success(result);
    }

    /**
     * 删除章节
     */
    @LogAnnotation(value = "删除章节", operation = "DELETE")
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteChapter(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        String role = getCurrentUserRole(request);
        // 🆕 校验章节归属
        Chapter existing = chapterService.getChapterById(id);
        if (existing == null) {
            return Result.fail(404, "章节不存在");
        }
        if (!canOperateChapter(existing, userId, role)) {
            return Result.fail(403, "只有作品作者才能删除章节");
        }
        boolean success = chapterService.deleteChapter(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.fail(400, "删除失败");
        }
    }
}