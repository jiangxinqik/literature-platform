package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.ArticleVO;
import com.literature.literature_platform.service.RecommendService;
import com.literature.literature_platform.util.CurrentUserUtil;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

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
     *
     * <p>excludeIds（G3，可选）：前端把「已经展示过的作品 id」用逗号拼成字符串传回来
     * （如 {@code excludeIds=12,15,18}），后端跳过这些作品实现「换一批」。
     * 用逗号字符串而不是数组参数：避开 axios 数组序列化成 {@code excludeIds[]=} 的坑。
     * 不传时行为与原来完全一致。
     */
    @GetMapping("/personal")
    public Result<List<ArticleVO>> getPersonalRecommend(
            HttpServletRequest request,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String excludeIds) {
        Long userId = CurrentUserUtil.getUserId(request, jwtUtil);
        if (userId == null) {
            return Result.success(recommendService.getHotRecommend(limit));
        }
        return Result.success(recommendService.getPersonalRecommend(userId, limit, parseIds(excludeIds)));
    }

    /**
     * 解析 excludeIds：「12,15,18」→ [12, 15, 18]
     *
     * <p>空白片段、非数字片段直接忽略（不报错，参数脏了最多是这轮排除没生效）；
     * 用 LinkedHashSet 去重并保持顺序；最多 200 个，防止超长参数拖慢解析。
     */
    private List<Long> parseIds(String excludeIds) {
        if (excludeIds == null || excludeIds.isBlank()) {
            return Collections.emptyList();
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (String part : excludeIds.split(",")) {
            if (ids.size() >= 200) {
                break;
            }
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                ids.add(Long.parseLong(trimmed));
            } catch (NumberFormatException ignored) {
                // 非数字片段直接跳过
            }
        }
        return new ArrayList<>(ids);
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
