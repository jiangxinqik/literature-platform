package com.literature.literature_platform.dto;

import java.math.BigDecimal;

public class ArticleCreateDTO {
    private String title;
    private String subtitle;
    private String content;
    private String summary;
    private String coverImage;
    private String category;
    private String tags;
    private String visibility;
    private BigDecimal price;
    private Integer isOriginal;
    private String sourceUrl;

    // 🆕 连载相关字段
    private Integer isSerial;      // 0-单篇，1-连载
    private String serialStatus;   // ONGOING-连载中，FINISHED-已完结
    private String novelType;      // 玄幻/都市/言情等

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

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getIsOriginal() { return isOriginal; }
    public void setIsOriginal(Integer isOriginal) { this.isOriginal = isOriginal; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    // 🆕 连载字段 getter/setter
    public Integer getIsSerial() { return isSerial; }
    public void setIsSerial(Integer isSerial) { this.isSerial = isSerial; }

    public String getSerialStatus() { return serialStatus; }
    public void setSerialStatus(String serialStatus) { this.serialStatus = serialStatus; }

    public String getNovelType() { return novelType; }
    public void setNovelType(String novelType) { this.novelType = novelType; }
}