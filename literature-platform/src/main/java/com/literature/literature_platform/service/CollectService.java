package com.literature.literature_platform.service;

import com.literature.literature_platform.dto.ArticleVO;

import java.util.List;

public interface CollectService {

    /**
     * 收藏
     */
    void collect(Long userId, Long articleId);

    /**
     * 取消收藏
     */
    void uncollect(Long userId, Long articleId);

    /**
     * 检查用户是否已收藏
     */
    boolean isCollected(Long userId, Long articleId);

    /**
     * 获取作品收藏数
     */
    int getCollectCount(Long articleId);

    /**
     * 获取用户收藏的作品列表
     */
    List<ArticleVO> getMyCollects(Long userId);

    /**
     * 获取用户收藏数量
     */
    int getCollectCountByUserId(Long userId);
}