package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.exception.BusinessException;
import com.literature.literature_platform.dto.*;
import com.literature.literature_platform.entity.Article;
import com.literature.literature_platform.entity.Chapter;
import com.literature.literature_platform.entity.User;
import com.literature.literature_platform.enums.ArticleStatusEnum;
import com.literature.literature_platform.enums.VisibilityEnum;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.mapper.ChapterMapper;
import com.literature.literature_platform.mapper.UserMapper;
import com.literature.literature_platform.service.ArticleService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final ChapterMapper chapterMapper;
    private final UserMapper userMapper;

    /**
     * 允许的排序字段白名单。
     * 说明：ArticleMapper.findList 里用的是 ${sortBy}（字符串直接拼接，不走预编译），
     * 所以排序参数必须限定在固定集合内，否则可被构造成 SQL 注入。
     */
    private static final Set<String> ALLOWED_SORT =
            Set.of("publish_time", "view_count", "like_count", "create_time", "id");

    public ArticleServiceImpl(ArticleMapper articleMapper, ChapterMapper chapterMapper, UserMapper userMapper) {
        this.articleMapper = articleMapper;
        this.chapterMapper = chapterMapper;
        this.userMapper = userMapper;
    }

    private String getAuthorDisplayName(Long authorId) {
        User user = userMapper.findById(authorId);
        if (user == null) return "未知作者";
        return user.getNickname() != null && !user.getNickname().trim().isEmpty() ? user.getNickname() : user.getUsername();
    }

    @Override
    @Transactional
    public ArticleVO createArticle(ArticleCreateDTO dto, Long authorId, String authorName) {
        Article article = new Article();
        article.setTitle(dto.getTitle());
        article.setSubtitle(dto.getSubtitle());
        article.setSummary(dto.getSummary());
        article.setCoverImage(dto.getCoverImage());
        article.setAuthorId(authorId);
        article.setAuthorName(getAuthorDisplayName(authorId));
        article.setCategory(dto.getCategory());
        article.setTags(dto.getTags());
        article.setStatus(ArticleStatusEnum.PUBLISHED.getCode());
        article.setVisibility(dto.getVisibility() != null ? dto.getVisibility() : "PUBLIC");
        article.setPrice(dto.getPrice());
        article.setIsOriginal(dto.getIsOriginal() != null ? dto.getIsOriginal() : 1);
        article.setSourceUrl(dto.getSourceUrl());
        article.setPublishTime(LocalDateTime.now());
        article.setNovelType(dto.getNovelType());

        if (dto.getIsSerial() == null || dto.getIsSerial() == 0) {
            article.setContent(dto.getContent());
            article.setWordCount(calculateWordCount(dto.getContent()));
            article.setIsSerial(0);
        } else {
            article.setContent(null);
            article.setWordCount(0);
            article.setIsSerial(1);
            article.setSerialStatus(dto.getSerialStatus() != null ? dto.getSerialStatus() : "ONGOING");
        }

        articleMapper.insert(article);
        return convertToVO(article, authorId, "AUTHOR");
    }

    @Override
    @Transactional
    public ArticleVO updateSerialStatus(ArticleUpdateDTO dto, Long currentUserId, String currentUserRole) {
        Article article = articleMapper.findById(dto.getId());
        if (article == null) throw new BusinessException(404, "作品不存在");

        if (!article.getAuthorId().equals(currentUserId) && !"ADMIN".equals(currentUserRole)) {
            throw new BusinessException(403, "无权限修改连载状态");
        }

        if (article.getIsSerial() == null || article.getIsSerial() != 1) {
            throw new BusinessException(400, "只有连载作品可以修改连载状态");
        }

        articleMapper.updateSerialStatus(dto.getId(), dto.getSerialStatus());
        article.setSerialStatus(dto.getSerialStatus());

        return convertToVO(article, currentUserId, currentUserRole);
    }

    @Override
    @Transactional
    public ArticleVO saveDraft(ArticleCreateDTO dto, Long authorId, String authorName) {
        Article article = new Article();
        article.setTitle(dto.getTitle());
        article.setSubtitle(dto.getSubtitle());
        article.setSummary(dto.getSummary());
        article.setCoverImage(dto.getCoverImage());
        article.setAuthorId(authorId);
        article.setAuthorName(getAuthorDisplayName(authorId));
        article.setCategory(dto.getCategory());
        article.setTags(dto.getTags());
        article.setStatus(ArticleStatusEnum.DRAFT.getCode());
        article.setVisibility(dto.getVisibility() != null ? dto.getVisibility() : "PUBLIC");
        article.setPrice(dto.getPrice());
        article.setIsOriginal(dto.getIsOriginal() != null ? dto.getIsOriginal() : 1);
        article.setSourceUrl(dto.getSourceUrl());
        article.setNovelType(dto.getNovelType());

        if (dto.getIsSerial() == null || dto.getIsSerial() == 0) {
            article.setContent(dto.getContent());
            article.setWordCount(calculateWordCount(dto.getContent()));
            article.setIsSerial(0);
        } else {
            article.setContent(null);
            article.setWordCount(0);
            article.setIsSerial(1);
            article.setSerialStatus(dto.getSerialStatus() != null ? dto.getSerialStatus() : "ONGOING");
        }

        articleMapper.insert(article);
        return convertToVO(article, authorId, "AUTHOR");
    }

    @Override
    @Transactional
    public ArticleVO createSerialArticle(ArticleCreateDTO dto, Long userId, String authorName) {
        Article article = new Article();
        BeanUtils.copyProperties(dto, article);
        article.setAuthorId(userId);
        article.setAuthorName(getAuthorDisplayName(userId));
        article.setStatus(ArticleStatusEnum.PUBLISHED.getCode());
        article.setPublishTime(LocalDateTime.now());
        article.setIsSerial(1);
        article.setSerialStatus(dto.getSerialStatus() != null ? dto.getSerialStatus() : "ONGOING");
        article.setNovelType(dto.getNovelType());
        article.setContent(null);
        article.setWordCount(0);
        articleMapper.insert(article);
        return convertToVO(article, userId, "AUTHOR");
    }

    @Override
    @Transactional
    public ArticleVO updateArticle(ArticleUpdateDTO dto, Long currentUserId, String currentUserRole) {
        Article article = articleMapper.findById(dto.getId());
        if (article == null) throw new BusinessException(404, "作品不存在");

        boolean isOwner = article.getAuthorId().equals(currentUserId);
        boolean isAdmin = "ADMIN".equals(currentUserRole);
        boolean isAuditor = "AUDITOR".equals(currentUserRole);

        if (!isOwner && !isAdmin && !isAuditor) {
            throw new BusinessException(403, "无权限修改该作品");
        }

        if (dto.getTitle() != null) article.setTitle(dto.getTitle());
        if (dto.getSubtitle() != null) article.setSubtitle(dto.getSubtitle());
        if (dto.getContent() != null) {
            article.setContent(dto.getContent());
            article.setWordCount(calculateWordCount(dto.getContent()));
        }
        if (dto.getSummary() != null) article.setSummary(dto.getSummary());
        if (dto.getCoverImage() != null) article.setCoverImage(dto.getCoverImage());
        if (dto.getCategory() != null) article.setCategory(dto.getCategory());
        if (dto.getTags() != null) article.setTags(dto.getTags());
        if (dto.getVisibility() != null) article.setVisibility(dto.getVisibility());
        if (dto.getPrice() != null) article.setPrice(dto.getPrice());
        if (dto.getIsOriginal() != null) article.setIsOriginal(dto.getIsOriginal());
        if (dto.getSourceUrl() != null) article.setSourceUrl(dto.getSourceUrl());
        if (dto.getSerialStatus() != null) article.setSerialStatus(dto.getSerialStatus());
        if (dto.getNovelType() != null) article.setNovelType(dto.getNovelType());

        articleMapper.update(article);
        Article updated = articleMapper.findById(article.getId());
        return convertToVO(updated, currentUserId, currentUserRole);
    }

    @Override
    @Transactional
    public void resubmitArticle(Long articleId, Long currentUserId) {
        Article article = articleMapper.findById(articleId);
        if (article == null) throw new BusinessException(404, "作品不存在");
        if (!article.getAuthorId().equals(currentUserId)) {
            throw new BusinessException(400, "只能重新发布自己的作品");
        }
        if (article.getStatus() == null || article.getStatus() != 4) {
            throw new BusinessException(400, "只有待编辑状态的作品才能重新发布");
        }

        String withdrawType = article.getWithdrawType();
        if ("AUTHOR".equals(withdrawType)) {
            articleMapper.updateStatus(articleId, 1);
            articleMapper.updatePublishTime(articleId);
        } else {
            articleMapper.updateStatus(articleId, 3);
        }
        articleMapper.updateWithdrawType(articleId, null);
    }

    @Override
    @Transactional
    public void withdrawArticle(Long articleId, Long currentUserId, String currentUserRole) {
        Article article = articleMapper.findById(articleId);
        if (article == null) throw new BusinessException(404, "作品不存在");

        if (!article.getAuthorId().equals(currentUserId) &&
                !"ADMIN".equals(currentUserRole) &&
                !"AUDITOR".equals(currentUserRole)) {
            throw new BusinessException(403, "无权限撤回该作品");
        }
        articleMapper.deleteById(articleId);
    }

    @Override
    public PageResult<ArticleVO> listArticles(ArticleListDTO dto, Long currentUserId, String currentUserRole) {
        Integer status = dto.getStatus();
        String visibility = dto.getVisibility();
        Long authorId = dto.getAuthorId();

        if (currentUserId == null && authorId != null) {
            currentUserId = authorId;
        }

        if (!"ADMIN".equals(currentUserRole)) {
            if (authorId != null && !authorId.equals(currentUserId)) {
                status = ArticleStatusEnum.PUBLISHED.getCode();
                visibility = VisibilityEnum.PUBLIC.getCode();
            } else if (authorId == null) {
                status = ArticleStatusEnum.PUBLISHED.getCode();
                visibility = VisibilityEnum.PUBLIC.getCode();
            }
        }

        // 排序参数白名单校验：sortBy 只接受固定字段名，sortOrder 只接受 ASC/DESC。
        // 因为 Mapper 里用的是 ${} 拼接（非预编译），这里是唯一能挡住注入的地方。
        String sortBy = dto.getSortBy();
        if (sortBy == null || !ALLOWED_SORT.contains(sortBy)) {
            sortBy = "publish_time";
        }
        String sortOrder = "ASC".equalsIgnoreCase(dto.getSortOrder()) ? "ASC" : "DESC";
        // 🆕 分页参数边界保护：pageNum/pageSize 非法值兜底
        int pageNum = (dto.getPageNum() == null || dto.getPageNum() < 1) ? 1 : dto.getPageNum();
        int pageSize = (dto.getPageSize() == null || dto.getPageSize() < 1) ? 10 : dto.getPageSize();
        Integer offset = (pageNum - 1) * pageSize;

        List<Article> articles = articleMapper.findList(
                dto.getKeyword(), dto.getCategory(), dto.getNovelType(), status, visibility,
                authorId, sortBy, sortOrder, offset, pageSize
        );

        Long total = articleMapper.countList(
                dto.getKeyword(), dto.getCategory(), dto.getNovelType(), status, visibility, authorId
        );

        List<ArticleVO> voList = new ArrayList<>();
        for (Article article : articles) {
            ArticleVO vo = convertToVO(article, authorId, currentUserRole);
            if (article.getIsSerial() != null && article.getIsSerial() == 1) {
                int chapterCount = chapterMapper.countByArticleId(article.getId());
                vo.setChapterCount(chapterCount);
            }
            voList.add(vo);
        }
        return new PageResult<>(total, pageNum, pageSize, voList);
    }

    @Override
    public ArticleVO getArticleDetail(Long articleId, Long currentUserId, String currentUserRole) {
        Article article = articleMapper.findById(articleId);
        if (article == null) throw new BusinessException(404, "作品不存在");

        boolean isOwner = article.getAuthorId().equals(currentUserId);
        boolean isAdmin = "ADMIN".equals(currentUserRole);
        boolean isAuditor = "AUDITOR".equals(currentUserRole);

        if (!isOwner && !isAdmin && !isAuditor) {
            if (!article.getStatus().equals(ArticleStatusEnum.PUBLISHED.getCode())) {
                throw new BusinessException(403, "该作品未发布，无权查看");
            }
            if (VisibilityEnum.PRIVATE.getCode().equals(article.getVisibility())) {
                throw new BusinessException(403, "该作品为私密，无权查看");
            }
        }

        if (!isOwner) {
            articleMapper.incrementViewCount(articleId);
            if (article.getViewCount() == null) {
                article.setViewCount(1);
            } else {
                article.setViewCount(article.getViewCount() + 1);
            }
        }

        ArticleVO vo = convertToVO(article, currentUserId, currentUserRole);
        if (article.getIsSerial() != null && article.getIsSerial() == 1) {
            int chapterCount = chapterMapper.countByArticleId(articleId);
            vo.setChapterCount(chapterCount);
            List<Chapter> chapters = chapterMapper.findByArticleId(articleId);
            vo.setChapters(chapters);
        }
        return vo;
    }

    @Override
    @Transactional
    public ArticleVO setVisibility(ArticleVisibilityDTO dto, Long currentUserId, String currentUserRole) {
        Article article = articleMapper.findById(dto.getArticleId());
        if (article == null) throw new BusinessException(404, "作品不存在");

        if (!article.getAuthorId().equals(currentUserId) && !"ADMIN".equals(currentUserRole)) {
            throw new BusinessException(403, "无权限修改可见范围");
        }

        articleMapper.updateVisibility(dto.getArticleId(), dto.getVisibility(), dto.getPrice());
        article.setVisibility(dto.getVisibility());
        article.setPrice(dto.getPrice());
        return convertToVO(article, currentUserId, currentUserRole);
    }

    @Override
    public boolean isSerialArticle(Long articleId) {
        Article article = articleMapper.findById(articleId);
        if (article == null) return false;
        return article.getIsSerial() != null && article.getIsSerial() == 1;
    }

    private int calculateWordCount(String content) {
        if (content == null) return 0;
        // 去除 HTML 标签
        String plainText = content.replaceAll("<[^>]+>", "");
        // 汉字、英文字母、数字算 1 个字
        int count = 0;
        Pattern pattern = Pattern.compile("[\\u4e00-\\u9fa5]|[a-zA-Z]+|[0-9]+");
        Matcher matcher = pattern.matcher(plainText);
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    private ArticleVO convertToVO(Article article, Long currentUserId, String currentUserRole) {
        ArticleVO vo = new ArticleVO();
        BeanUtils.copyProperties(article, vo);

        vo.setIsSerial(article.getIsSerial());
        vo.setSerialStatus(article.getSerialStatus());
        vo.setNovelType(article.getNovelType());

        vo.setStatusText(ArticleStatusEnum.getDescByCode(article.getStatus()));
        vo.setVisibilityText(VisibilityEnum.getDescByCode(article.getVisibility()));

        // 🆕 强制处理下架原因
        if (article.getStatus() != null && article.getStatus() == 4) {
            if ("AUTHOR".equals(article.getWithdrawType())) {
                vo.setRejectReason("作者本人主动下架");
            } else {
                String reason = article.getRejectReason();
                if (reason == null || reason.trim().isEmpty()) {
                    vo.setRejectReason("审核员未填写具体原因");
                } else {
                    vo.setRejectReason(reason);
                }
            }
        }

        boolean isAdmin = "ADMIN".equals(currentUserRole);
        boolean isAuditor = "AUDITOR".equals(currentUserRole);
        boolean isAuthor = article.getAuthorId() != null && currentUserId != null && article.getAuthorId().equals(currentUserId);

        vo.setCanEdit(isAuthor || isAdmin || isAuditor);
        vo.setCanDelete(isAuthor || isAdmin || isAuditor);

        return vo;
    }

    @Override
    @Transactional
    public void publishDraft(Long articleId, Long currentUserId) {
        Article article = articleMapper.findById(articleId);
        if (article == null) throw new BusinessException(404, "作品不存在");
        if (!article.getAuthorId().equals(currentUserId)) {
            throw new BusinessException(400, "只能发布自己的作品");
        }
        if (article.getStatus() == null || article.getStatus() != 0) {
            throw new BusinessException(400, "只有草稿状态的作品才能发布");
        }
        if (article.getIsSerial() == null || article.getIsSerial() == 0) {
            if (article.getContent() == null || article.getContent().trim().isEmpty()) {
                throw new BusinessException(400, "请先在编辑页填写正文再发布");
            }
        }
        articleMapper.updateStatus(articleId, 1);
        articleMapper.updatePublishTime(articleId);
    }

    @Override
    @Transactional
    public void authorWithdraw(Long articleId, Long currentUserId) {
        Article article = articleMapper.findById(articleId);
        if (article == null) throw new BusinessException(404, "作品不存在");
        if (!article.getAuthorId().equals(currentUserId)) {
            throw new BusinessException(400, "只能下架自己的作品");
        }
        if (article.getStatus() == null || article.getStatus() != 1) {
            throw new BusinessException(400, "只有已发布的作品才能下架");
        }
        articleMapper.updateStatus(articleId, 4);
        articleMapper.updateWithdrawType(articleId, "AUTHOR");
    }

    @Override
    public List<ArticleVO> listDeletedArticles(Long currentUserId) {
        List<Article> deleted = articleMapper.findDeletedByAuthorId(currentUserId);
        return deleted.stream()
                .map(a -> convertToVO(a, currentUserId, "AUTHOR"))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void restoreArticle(Long articleId, Long currentUserId) {
        // findById 只查 deleted=0，这里需要单独查回收站里的记录，防止越权恢复他人作品
        Article article = articleMapper.findDeletedByAuthorId(currentUserId).stream()
                .filter(a -> a.getId().equals(articleId))
                .findFirst()
                .orElseThrow(() -> new BusinessException(404, "回收站中不存在该作品"));
        if (!article.getAuthorId().equals(currentUserId)) {
            throw new BusinessException(403, "只能恢复自己的作品");
        }
        articleMapper.restoreById(articleId);
    }
}