package com.literature.literature_platform.dto;

import java.math.BigDecimal;

public class ArticleVisibilityDTO {
    private Long articleId;
    private String visibility;
    private BigDecimal price;

    public Long getArticleId() { return articleId; }
    public void setArticleId(Long articleId) { this.articleId = articleId; }

    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}