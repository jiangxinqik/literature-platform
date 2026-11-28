package com.literature.literature_platform.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ArticleVisibilityDTO {
    private Long articleId;
    private String visibility;
    private BigDecimal price;

}
