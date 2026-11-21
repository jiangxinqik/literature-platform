package com.literature.literature_platform.service;

import com.literature.literature_platform.dto.ArticleVO;
import java.util.List;

public interface RecommendService {

    /**
     * 获取热门推荐（按综合热度排序）
     */
    List<ArticleVO> getHotRecommend(int limit);

    /**
     * 获取为你推荐（基于用户兴趣）
     */
    List<ArticleVO> getPersonalRecommend(Long userId, int limit);

    /**
     * 获取最新推荐
     */
    List<ArticleVO> getLatestRecommend(int limit);
}