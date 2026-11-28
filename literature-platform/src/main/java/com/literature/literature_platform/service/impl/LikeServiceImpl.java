package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.exception.BusinessException;
import com.literature.literature_platform.entity.Article;
import com.literature.literature_platform.entity.Like;
import com.literature.literature_platform.entity.User;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.mapper.LikeMapper;
import com.literature.literature_platform.mapper.UserMapper;
import com.literature.literature_platform.service.LikeService;
import com.literature.literature_platform.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeServiceImpl implements LikeService {

    private final LikeMapper likeMapper;
    private final ArticleMapper articleMapper;
    private final UserMapper userMapper;                    // ⬅️ 新增
    private final NotificationService notificationService;   // ⬅️ 新增

    public LikeServiceImpl(LikeMapper likeMapper,
                           ArticleMapper articleMapper,
                           UserMapper userMapper,              // ⬅️ 新增
                           NotificationService notificationService) {  // ⬅️ 新增
        this.likeMapper = likeMapper;
        this.articleMapper = articleMapper;
        this.userMapper = userMapper;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public void like(Long userId, Long articleId) {
        // 检查是否已点赞
        int count = likeMapper.countByUserAndArticle(userId, articleId);
        if (count > 0) {
            throw new BusinessException(409, "您已经点赞过了");
        }

        // ⬇️ 查询文章（用于获取作者ID和标题）
        Article article = articleMapper.findById(articleId);
        if (article == null) {
            throw new BusinessException(404, "作品不存在");
        }

        // 插入点赞记录
        Like like = new Like();
        like.setUserId(userId);
        like.setArticleId(articleId);
        likeMapper.insert(like);

        // 更新文章的点赞数 +1
        articleMapper.incrementLikeCount(articleId);

        // 发送通知（点赞人不是作品作者本人）
        if (!userId.equals(article.getAuthorId())) {
            User user = userMapper.findById(userId);
            String userName = user.getNickname() != null ? user.getNickname() : user.getUsername();
            notificationService.sendLikeNotification(
                    article.getAuthorId(),
                    articleId,
                    article.getTitle(),
                    userId,
                    userName
            );
        }
    }

    @Override
    @Transactional
    public void unlike(Long userId, Long articleId) {
        // 检查是否已点赞
        int count = likeMapper.countByUserAndArticle(userId, articleId);
        if (count == 0) {
            throw new BusinessException(409, "您还没有点赞");
        }

        // 删除点赞记录
        likeMapper.delete(userId, articleId);

        // 更新文章的点赞数 -1
        articleMapper.decrementLikeCount(articleId);
    }

    @Override
    public boolean isLiked(Long userId, Long articleId) {
        if (userId == null) {
            return false;
        }
        return likeMapper.countByUserAndArticle(userId, articleId) > 0;
    }

    @Override
    public int getLikeCount(Long articleId) {
        return likeMapper.countByArticleId(articleId);
    }
}