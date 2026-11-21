package com.literature.literature_platform.service;

public interface LikeService {

    /**
     * 点赞
     */
    void like(Long userId, Long articleId);

    /**
     * 取消点赞
     */
    void unlike(Long userId, Long articleId);

    /**
     * 检查用户是否已点赞
     */
    boolean isLiked(Long userId, Long articleId);

    /**
     * 获取作品点赞数
     */
    int getLikeCount(Long articleId);
}