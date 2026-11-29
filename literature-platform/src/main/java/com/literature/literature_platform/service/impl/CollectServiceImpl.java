package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.exception.BusinessException;
import com.literature.literature_platform.dto.ArticleVO;
import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Article;
import com.literature.literature_platform.entity.Collect;
import com.literature.literature_platform.entity.User;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.mapper.CollectMapper;
import com.literature.literature_platform.mapper.UserMapper;
import com.literature.literature_platform.service.CollectService;
import com.literature.literature_platform.service.NotificationService;
import com.literature.literature_platform.enums.ArticleStatusEnum;
import com.literature.literature_platform.enums.VisibilityEnum;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
            throw new BusinessException(409, "您已经收藏过了");
        }

        // 查询文章信息
        Article article = articleMapper.findById(articleId);
        if (article == null) {
            throw new BusinessException(404, "作品不存在");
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
            throw new BusinessException(409, "您还没有收藏");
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
    public PageResult<ArticleVO> getMyCollects(Long userId, int pageNum, int pageSize) {
        // 1. 先查总数，构造分页壳
        int total = collectMapper.countByUserId(userId);
        PageResult<ArticleVO> page = new PageResult<>((long) total, pageNum, pageSize, new ArrayList<>());
        if (total == 0) {
            return page;
        }

        // 2. 分页取收藏的作品 ID（1 条 SQL，LIMIT 分页）
        int offset = (pageNum - 1) * pageSize;
        List<Long> articleIds = collectMapper.findArticleIdsByUserIdPage(userId, offset, pageSize);
        if (articleIds == null || articleIds.isEmpty()) {
            return page;
        }

        // 3. 一次 IN 查询把所有作品取回来（1 条 SQL）
        //    改造前是循环里 articleMapper.findById，收藏 N 篇就发 N+1 条 SQL
        List<Article> articles = articleMapper.findByIds(articleIds);

        // 4. IN 查询不保证顺序，用 Map 装一遍后再按"收藏顺序"输出
        Map<Long, Article> byId = new HashMap<>();
        for (Article article : articles) {
            byId.put(article.getId(), article);
        }

        List<ArticleVO> result = new ArrayList<>();
        for (Long articleId : articleIds) {
            Article article = byId.get(articleId);
            // 已删除的作品直接跳过（findByIds 的 SQL 已经过滤过一次，这里是双保险）
            if (article != null && article.getDeleted() != null && article.getDeleted() == 0) {
                result.add(convertToVO(article, userId));
            }
        }
        page.setList(result);
        return page;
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
        String desc = ArticleStatusEnum.getDescByCode(status);
        return desc != null ? desc : "未知";
    }

    private String getVisibilityText(String visibility) {
        if (visibility == null) return "未知";
        String desc = VisibilityEnum.getDescByCode(visibility);
        return desc != null ? desc : "未知";
    }
}