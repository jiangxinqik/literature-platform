package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.ArticleVO;
import com.literature.literature_platform.service.RecommendService;
import com.literature.literature_platform.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    @Autowired
    private RecommendService recommendService;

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
     * 🆕 userId 改为可选，缺省时降级为热门推荐，避免 500
     */
    @GetMapping("/personal")
    public Result<List<ArticleVO>> getPersonalRecommend(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        if (userId == null) {
            List<ArticleVO> list = recommendService.getHotRecommend(limit);
            return Result.success(list);
        }
        List<ArticleVO> list = recommendService.getPersonalRecommend(userId, limit);
        return Result.success(list);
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