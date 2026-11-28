package com.literature.literature_platform.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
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

    // 🆕 连载字段 getter/setter
}
