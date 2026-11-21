package com.literature.literature_platform.entity;

import java.time.LocalDateTime;

/**
 * 章节实体类
 */
public class Chapter {

    private Long id;
    private Long articleId;          // 所属作品ID
    private String chapterNumber;    // 章节号（作者自定义，如"序章"、"第3章"、"番外篇"）
    private String chapterTitle;     // 章节名（选填）
    private String content;          // 章节正文
    private Integer wordCount;       // 字数
    private Integer viewCount;       // 浏览量
    private Integer sortOrder;       // 排序序号（用于章节列表排序）
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // ===== getter/setter =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getArticleId() { return articleId; }
    public void setArticleId(Long articleId) { this.articleId = articleId; }

    public String getChapterNumber() { return chapterNumber; }
    public void setChapterNumber(String chapterNumber) { this.chapterNumber = chapterNumber; }

    public String getChapterTitle() { return chapterTitle; }
    public void setChapterTitle(String chapterTitle) { this.chapterTitle = chapterTitle; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Integer getWordCount() { return wordCount; }
    public void setWordCount(Integer wordCount) { this.wordCount = wordCount; }

    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}