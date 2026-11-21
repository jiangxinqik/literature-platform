package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.dto.ArticleVO;
import com.literature.literature_platform.entity.Article;
import com.literature.literature_platform.entity.Collect;
import com.literature.literature_platform.entity.User;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.mapper.CollectMapper;
import com.literature.literature_platform.mapper.UserMapper;
import com.literature.literature_platform.service.CollectService;
import com.literature.literature_platform.service.NotificationService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CollectServiceImpl implements CollectService {

    private final CollectMapper collectMapper;
    private final ArticleMapper articleMapper;
    private final UserMapper userMapper;                    // ⬅️ 新增
    private final NotificationService notificationService;   // ⬅️ 新增

    public CollectServiceImpl(CollectMapper collectMapper,
                              ArticleMapper articleMapper,
                              UserMapper userMapper,              // ⬅️ 新增
                              NotificationService notificationService) {  // ⬅️ 新增
        this.collectMapper = collectMapper;
        this.articleMapper = articleMapper;
        this.userMapper = userMapper;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public void collect(Long userId, Long articleId) {
        int count = collectMapper.countByUserAndArticle(userId, articleId);
        if (count > 0) {
            throw new RuntimeException("您已经收藏过了");
        }

        // 查询文章信息
        Article article = articleMapper.findById(articleId);
        if (article == null) {
            throw new RuntimeException("作品不存在");
        }

        Collect collect = new Collect();
        collect.setUserId(userId);
        collect.setArticleId(articleId);
        collectMapper.insert(collect);

        articleMapper.incrementCollectCount(articleId);

        // 🆕 发送收藏通知（收藏人不是作品作者本人）
        if (!userId.equals(article.getAuthorId())) {
            User user = userMapper.findById(userId);
            String userName = user.getNickname() != null ? user.getNickname() : user.getUsername();
            notificationService.sendCollectNotification(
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
    public void uncollect(Long userId, Long articleId) {
        int count = collectMapper.countByUserAndArticle(userId, articleId);
        if (count == 0) {
            throw new RuntimeException("您还没有收藏");
        }

        collectMapper.delete(userId, articleId);
        articleMapper.decrementCollectCount(articleId);
    }

    @Override
    public boolean isCollected(Long userId, Long articleId) {
        if (userId == null) {
            return false;
        }
        return collectMapper.countByUserAndArticle(userId, articleId) > 0;
    }

    @Override
    public int getCollectCount(Long articleId) {
        return collectMapper.countByArticleId(articleId);
    }

    @Override
    public int getCollectCountByUserId(Long userId) {
        return collectMapper.countByUserId(userId);
    }

    @Override
    public List<ArticleVO> getMyCollects(Long userId) {
        // 1. 获取用户收藏的文章ID列表
        List<Long> articleIds = collectMapper.findArticleIdsByUserId(userId);

        List<ArticleVO> result = new ArrayList<>();
        for (Long articleId : articleIds) {
            // 2. 查询文章详情
            Article article = articleMapper.findById(articleId);
            if (article != null && article.getDeleted() == 0) {
                // 3. 转换为VO
                ArticleVO vo = convertToVO(article, userId);
                result.add(vo);
            }
        }
        return result;
    }

    /**
     * 转换为VO（简化版，不依赖外部角色）
     */
    private ArticleVO convertToVO(Article article, Long userId) {
        ArticleVO vo = new ArticleVO();
        BeanUtils.copyProperties(article, vo);
        // 设置状态文本
        vo.setStatusText(getStatusText(article.getStatus()));
        // 设置可见范围文本
        vo.setVisibilityText(getVisibilityText(article.getVisibility()));
        // 设置权限
        boolean isAuthor = article.getAuthorId() != null && article.getAuthorId().equals(userId);
        vo.setCanEdit(isAuthor);
        vo.setCanDelete(isAuthor);
        return vo;
    }

    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "草稿";
            case 1: return "已发布";
            case 2: return "已撤回";
            case 3: return "审核中";
            case 4: return "待编辑";
            default: return "未知";
        }
    }

    private String getVisibilityText(String visibility) {
        if (visibility == null) return "未知";
        switch (visibility) {
            case "PUBLIC": return "公开";
            case "PRIVATE": return "私密";
            case "PAID": return "付费";
            default: return "未知";
        }
    }
}