package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.dto.ArticleVO;
import com.literature.literature_platform.entity.Article;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.mapper.CollectMapper;
import com.literature.literature_platform.mapper.CommentMapper;
import com.literature.literature_platform.mapper.LikeMapper;
import com.literature.literature_platform.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐服务
 *
 * <p>「为你推荐」采用<b>多路加权融合</b>而非协同过滤，原因是本站的行为数据规模
 * （用户数十、作品数十、真实互动数百）远低于协同过滤所需的数量级：用户—物品
 * 矩阵约九成是空白，任意两件作品的共同用户集合多为 0 或 1 人，相似度算出来
 * 非 0 即 1，推荐结果会退化得与随机无异。因此改用可直接解释的加权打分：</p>
 *
 * <pre>
 *   score = 0.40 × 热度 + 0.30 × 类目偏好 + 0.15 × 作者偏好 + 0.15 × 时效
 * </pre>
 *
 * <p>每一项都先归一化到 [0,1] 再加权，保证权重可读、可调、可对答辩解释。
 * 行为数据不足时自动降级为热门榜（冷启动兜底）。</p>
 */
@Service
public class RecommendServiceImpl implements RecommendService {

    /** 热度权重：全站普遍受欢迎程度 */
    private static final double W_HEAT = 0.40;
    /** 类目权重：与用户历史口味吻合度 */
    private static final double W_CATEGORY = 0.30;
    /** 作者权重：用户是否反复读同一位作者 */
    private static final double W_AUTHOR = 0.15;
    /** 时效权重：新作品优先 */
    private static final double W_FRESHNESS = 0.15;

    /** 时效半衰期（天）：发布满 30 天，新鲜度贡献减半 */
    private static final double FRESHNESS_HALF_LIFE_DAYS = 30.0;

    /** 候选池上限，作品量涨上来后仍能控制在毫秒级 */
    private static final int CANDIDATE_POOL = 500;

    /** 类目权重衰减：接口已按频次降序返回，越靠前越能代表口味 */
    private static final double[] CATEGORY_DECAY = {1.0, 0.75, 0.5};

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private LikeMapper likeMapper;

    @Autowired
    private CollectMapper collectMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public List<ArticleVO> getHotRecommend(int limit) {
        List<Article> articles = articleMapper.findHotArticles(limit);
        if (articles == null || articles.isEmpty()) {
            return new ArrayList<>();
        }
        return articles.stream()
                .map(this::convertToVO)
                .peek(vo -> vo.setRecommendReason("近期热门"))
                .collect(Collectors.toList());
    }

    @Override
    public List<ArticleVO> getLatestRecommend(int limit) {
        List<Article> articles = articleMapper.findLatestArticles(limit);
        if (articles == null || articles.isEmpty()) {
            return new ArrayList<>();
        }
        return articles.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ArticleVO> getPersonalRecommend(Long userId, int limit) {
        // 保留 2 参签名（既有单测/调用方编译不受影响），内部转调 3 参、不排除任何作品
        return getPersonalRecommend(userId, limit, Collections.emptyList());
    }

    @Override
    public List<ArticleVO> getPersonalRecommend(Long userId, int limit, List<Long> excludeIds) {
        if (userId == null) {
            return getHotRecommend(limit);
        }

        // 「换一批」（G3）：前端把已展示过的作品 id 传回来，下面所有取数分支都跳过这些
        Set<Long> excluded = (excludeIds == null || excludeIds.isEmpty())
                ? Collections.emptySet()
                : new HashSet<>(excludeIds);

        List<Article> candidates = articleMapper.findRecommendCandidates(CANDIDATE_POOL);
        if (candidates == null || candidates.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, Double> categoryWeights = buildCategoryWeights(userId);
        Map<Long, Double> authorWeights = buildAuthorWeights(userId);

        // 冷启动：没有任何历史行为，个性化无从谈起，用热门兜底，
        // 但理由改标为「为你精选」，与纯热门区区分，让新号也能看到「为你推荐」区块。
        // 换一批时同样要把已展示的排除掉，所以热门多取 excluded.size() 个再过滤。
        if (categoryWeights.isEmpty() && authorWeights.isEmpty()) {
            return getHotRecommend(limit + excluded.size()).stream()
                    .filter(vo -> vo.getId() == null || !excluded.contains(vo.getId()))
                    .limit(limit)
                    .peek(vo -> vo.setRecommendReason("为你精选的新作品"))
                    .collect(Collectors.toList());
        }

        // 已点赞 / 收藏 / 评论过的不再重复推荐
        Set<Long> interacted = new HashSet<>();
        interacted.addAll(safeList(likeMapper.findArticleIdsByUserId(userId)));
        interacted.addAll(safeList(collectMapper.findArticleIdsByUserId(userId)));
        interacted.addAll(safeList(commentMapper.findArticleIdsByUserId(userId)));

        double maxLogHeat = 0.0;
        for (Article article : candidates) {
            maxLogHeat = Math.max(maxLogHeat, Math.log1p(rawHeat(article)));
        }
        double maxCategoryWeight = maxOf(categoryWeights.values());
        double maxAuthorWeight = maxOf(authorWeights.values());
        LocalDateTime now = LocalDateTime.now();

        Map<Long, Double> scores = new HashMap<>();
        Map<Long, String> reasons = new HashMap<>();
        List<Article> ranked = new ArrayList<>();

        for (Article article : candidates) {
            Long id = article.getId();
            if (id == null || interacted.contains(id) || excluded.contains(id)) {
                continue;
            }
            // 不把自己写的作品推给自己
            if (article.getAuthorId() != null && article.getAuthorId().equals(userId)) {
                continue;
            }

            double heat = maxLogHeat > 0 ? Math.log1p(rawHeat(article)) / maxLogHeat : 0.0;

            double category = 0.0;
            if (article.getCategory() != null && maxCategoryWeight > 0) {
                category = categoryWeights.getOrDefault(article.getCategory(), 0.0) / maxCategoryWeight;
            }

            double author = 0.0;
            if (article.getAuthorId() != null && maxAuthorWeight > 0) {
                author = authorWeights.getOrDefault(article.getAuthorId(), 0.0) / maxAuthorWeight;
            }

            double fresh = freshness(article.getPublishTime(), now);

            double score = W_HEAT * heat + W_CATEGORY * category + W_AUTHOR * author + W_FRESHNESS * fresh;

            scores.put(id, score);
            reasons.put(id, buildReason(article, category, author));
            ranked.add(article);
        }

        ranked.sort((a, b) -> Double.compare(scores.get(b.getId()), scores.get(a.getId())));

        List<ArticleVO> result = new ArrayList<>();
        for (Article article : ranked) {
            if (result.size() >= limit) {
                break;
            }
            ArticleVO vo = convertToVO(article);
            vo.setRecommendScore(round(scores.get(article.getId())));
            vo.setRecommendReason(reasons.get(article.getId()));
            result.add(vo);
        }

        // 候选不足时用热门补齐，避免「为你推荐」出现半截列表；
        // 换一批时补齐也要跳过已排除的，否则会把刚展示过的又补回来
        if (result.size() < limit) {
            Set<Long> shown = result.stream().map(ArticleVO::getId).collect(Collectors.toSet());
            for (ArticleVO hot : getHotRecommend(limit * 2 + excluded.size())) {
                if (result.size() >= limit) {
                    break;
                }
                if (hot.getId() == null || shown.contains(hot.getId()) || excluded.contains(hot.getId())) {
                    continue;
                }
                hot.setRecommendReason("近期热门");
                result.add(hot);
                shown.add(hot.getId());
            }
        }
        return result;
    }

    // ==================== 画像与打分辅助 ====================

    private Map<String, Double> buildCategoryWeights(Long userId) {
        Map<String, Double> weights = new HashMap<>();
        addCategoryWeights(weights, likeMapper.getFavoriteCategoriesByUser(userId), 1.0);
        // 收藏比点赞更能代表长期口味，来源强度更高
        addCategoryWeights(weights, collectMapper.getFavoriteCategoriesByUser(userId), 1.5);
        return weights;
    }

    private void addCategoryWeights(Map<String, Double> target, List<String> categories, double sourceWeight) {
        if (categories == null || categories.isEmpty()) {
            return;
        }
        for (int i = 0; i < categories.size() && i < CATEGORY_DECAY.length; i++) {
            String category = categories.get(i);
            if (category == null || category.trim().isEmpty()) {
                continue;
            }
            target.merge(category, sourceWeight * CATEGORY_DECAY[i], Double::sum);
        }
    }

    private Map<Long, Double> buildAuthorWeights(Long userId) {
        Map<Long, Double> weights = new HashMap<>();
        List<Long> authorIds = articleMapper.findFavoriteAuthorIds(userId);
        if (authorIds == null) {
            return weights;
        }
        for (Long authorId : authorIds) {
            if (authorId != null) {
                weights.merge(authorId, 1.0, Double::sum);
            }
        }
        return weights;
    }

    /** 热度原始分：四个互动指标按信息量加权求和 */
    private double rawHeat(Article article) {
        return nz(article.getViewCount()) * 1.0
                + nz(article.getLikeCount()) * 3.0
                + nz(article.getCollectCount()) * 5.0
                + nz(article.getCommentCount()) * 4.0;
    }

    /** 时效分：以半衰期衰减，越新越接近 1 */
    private double freshness(LocalDateTime publishTime, LocalDateTime now) {
        if (publishTime == null) {
            return 0.0;
        }
        long days = ChronoUnit.DAYS.between(publishTime, now);
        if (days < 0) {
            days = 0;
        }
        return 1.0 / (1.0 + days / FRESHNESS_HALF_LIFE_DAYS);
    }

    /** 生成推荐理由，供前端直接展示 */
    private String buildReason(Article article, double categoryScore, double authorScore) {
        boolean byCategory = categoryScore > 0.05;
        boolean byAuthor = authorScore > 0.05;

        if (byCategory && byAuthor) {
            return "你常看「" + article.getCategory() + "」，也读过这位作者";
        }
        if (byCategory) {
            return "你常看「" + article.getCategory() + "」类作品";
        }
        if (byAuthor) {
            return "你读过的作者有新作品";
        }
        return "近期热门";
    }

    private double nz(Integer value) {
        return value == null ? 0 : value;
    }

    private double maxOf(Collection<Double> values) {
        double max = 0.0;
        for (Double value : values) {
            if (value != null && value > max) {
                max = value;
            }
        }
        return max;
    }

    private <T> List<T> safeList(List<T> list) {
        return list == null ? Collections.emptyList() : list;
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }

    private ArticleVO convertToVO(Article article) {
        ArticleVO vo = new ArticleVO();
        vo.setId(article.getId());
        vo.setTitle(article.getTitle());
        vo.setSubtitle(article.getSubtitle());
        vo.setContent(article.getContent());
        vo.setSummary(article.getSummary());
        vo.setCoverImage(article.getCoverImage());
        vo.setAuthorId(article.getAuthorId());
        vo.setAuthorName(article.getAuthorName());
        vo.setCategory(article.getCategory());
        vo.setTags(article.getTags());
        vo.setStatus(article.getStatus());
        vo.setVisibility(article.getVisibility());
        vo.setPrice(article.getPrice());
        vo.setViewCount(article.getViewCount());
        vo.setLikeCount(article.getLikeCount());
        vo.setCollectCount(article.getCollectCount());
        vo.setCommentCount(article.getCommentCount());
        vo.setWordCount(article.getWordCount());
        vo.setIsOriginal(article.getIsOriginal());
        vo.setSourceUrl(article.getSourceUrl());
        vo.setPublishTime(article.getPublishTime());
        vo.setUpdateTime(article.getUpdateTime());
        vo.setCreateTime(article.getCreateTime());
        // 补齐前端列表可能要用的连载信息
        vo.setIsSerial(article.getIsSerial());
        vo.setSerialStatus(article.getSerialStatus());
        vo.setNovelType(article.getNovelType());
        return vo;
    }
}
