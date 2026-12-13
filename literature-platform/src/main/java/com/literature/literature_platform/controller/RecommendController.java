package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.ArticleVO;
import com.literature.literature_platform.service.RecommendService;
import com.literature.literature_platform.util.CurrentUserUtil;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 推荐接口。
 *
 * <p><b>F10</b>：{@code /personal} 原来用 {@code @RequestParam Long userId}，
 * 而本路径在公开只读前缀里，等于任何人都能 {@code ?userId=1}、{@code ?userId=2} 把别人的
 * 推荐画像刷一遍。现在改成从 Token 里解 userId，前端无法冒充；未登录自动降级为热门。
 */
@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    private final RecommendService recommendService;
    private final JwtUtil jwtUtil;

    public RecommendController(RecommendService recommendService, JwtUtil jwtUtil) {
        this.recommendService = recommendService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 热门推荐
     */
    @GetMapping("/hot")
    public Result<List<ArticleVO>> getHotRecommend(
            @RequestParam(defaultValue = "10") int limit) {
        List<ArticleVO> list = recommendService.getHotRecommend(limit);
        return Result.success(list);
    }

    /**
     * 为你推荐
     *
     * <p>userId 只从 Token 取；未登录（或 Token 无效）→ 降级为热门推荐，避免 500。
     * 游客账号登录后有自己的 id，同样能看到属于它的推荐。
     */
    @GetMapping("/personal")
    public Result<List<ArticleVO>> getPersonalRecommend(
            HttpServletRequest request,
            @RequestParam(defaultValue = "10") int limit) {
        Long userId = CurrentUserUtil.getUserId(request, jwtUtil);
        if (userId == null) {
            return Result.success(recommendService.getHotRecommend(limit));
        }
        return Result.success(recommendService.getPersonalRecommend(userId, limit));
    }

    /**
     * 最新推荐
     */
    @GetMapping("/latest")
    public Result<List<ArticleVO>> getLatestRecommend(
            @RequestParam(defaultValue = "10") int limit) {
        List<ArticleVO> list = recommendService.getLatestRecommend(limit);
        return Result.success(list);
    }
}
