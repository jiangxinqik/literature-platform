package com.literature.literature_platform.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Article {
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
    private String rejectReason;
    private String visibility;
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
    private Integer deleted;

    // 🆕 连载相关字段
    private Integer isSerial;        // 0-单篇，1-连载
    private String serialStatus;     // ONGOING-连载中，FINISHED-已完结
    private String novelType;        // 玄幻/都市/言情等

    // ---------- getter/setter ----------
    // 🆕 连载字段 getter/setter
    private String withdrawType;
}
