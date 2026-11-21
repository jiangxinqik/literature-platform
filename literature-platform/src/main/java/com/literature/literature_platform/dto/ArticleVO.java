package com.literature.literature_platform.dto;

import com.literature.literature_platform.entity.Chapter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ArticleVO {
    private Long id;
    private String title;
    private String subtitle;
    private String content;
    private String summary;
    private String coverImage;
    private Long authorId;
    private String authorName;
    private String category;
    private String tags;
    private Integer status;
    private String statusText;
    private String visibility;
    private String visibilityText;
    private BigDecimal price;
    private Integer viewCount;
    private Integer likeCount;
    private Integer collectCount;
    private Integer commentCount;
    private Integer wordCount;
    private Integer isOriginal;
    private String sourceUrl;
    private LocalDateTime publishTime;
    private LocalDateTime updateTime;
    private LocalDateTime createTime;
    private Boolean canEdit;
    private Boolean canDelete;

    // 🆕 审核拒绝原因
    private String rejectReason;

    // 🆕 连载相关字段
    private Integer isSerial;
    private String serialStatus;
    private String novelType;
    private Integer chapterCount;
    private List<Chapter> chapters;

    // ===== getter/setter =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getCoverImage() { return coverImage; }
    public void setCoverImage(String coverImage) { this.coverImage = coverImage; }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public String getStatusText() { return statusText; }
    public void setStatusText(String statusText) { this.statusText = statusText; }

    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }

    public String getVisibilityText() { return visibilityText; }
    public void setVisibilityText(String visibilityText) { this.visibilityText = visibilityText; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }

    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }

    public Integer getCollectCount() { return collectCount; }
    public void setCollectCount(Integer collectCount) { this.collectCount = collectCount; }

    public Integer getCommentCount() { return commentCount; }
    public void setCommentCount(Integer commentCount) { this.commentCount = commentCount; }

    public Integer getWordCount() { return wordCount; }
    public void setWordCount(Integer wordCount) { this.wordCount = wordCount; }

    public Integer getIsOriginal() { return isOriginal; }
    public void setIsOriginal(Integer isOriginal) { this.isOriginal = isOriginal; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public LocalDateTime getPublishTime() { return publishTime; }
    public void setPublishTime(LocalDateTime publishTime) { this.publishTime = publishTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public Boolean getCanEdit() { return canEdit; }
    public void setCanEdit(Boolean canEdit) { this.canEdit = canEdit; }

    public Boolean getCanDelete() { return canDelete; }
    public void setCanDelete(Boolean canDelete) { this.canDelete = canDelete; }

    // 🆕 审核原因 getter/setter
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }

    // 🆕 连载字段 getter/setter
    public Integer getIsSerial() {
        return isSerial != null ? isSerial : 0;
    }
    public void setIsSerial(Integer isSerial) { this.isSerial = isSerial; }

    public String getSerialStatus() { return serialStatus; }
    public void setSerialStatus(String serialStatus) { this.serialStatus = serialStatus; }

    public String getNovelType() { return novelType; }
    public void setNovelType(String novelType) { this.novelType = novelType; }

    public Integer getChapterCount() { return chapterCount; }
    public void setChapterCount(Integer chapterCount) { this.chapterCount = chapterCount; }

    public List<Chapter> getChapters() { return chapters; }
    public void setChapters(List<Chapter> chapters) { this.chapters = chapters; }

    private String withdrawType;
    public String getWithdrawType() { return withdrawType; }
    public void setWithdrawType(String withdrawType) { this.withdrawType = withdrawType; }

    // 🆕 推荐附加信息：仅推荐接口返回，其余接口为 null
    private String recommendReason;
    public String getRecommendReason() { return recommendReason; }
    public void setRecommendReason(String recommendReason) { this.recommendReason = recommendReason; }

    private Double recommendScore;
    public Double getRecommendScore() { return recommendScore; }
    public void setRecommendScore(Double recommendScore) { this.recommendScore = recommendScore; }
}