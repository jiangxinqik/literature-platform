package com.literature.literature_platform.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 轮播图实体类
 */
@Data
public class Banner {

    private Long id;
    private String title;
    private String imageUrl;
    private String linkUrl;
    private String linkType;    // ARTICLE-作品，URL-外部链接
    private Long linkId;        // 关联ID（作品ID等）
    private Integer sortOrder;
    private Integer status;     // 0-禁用，1-启用
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // ===== getter/setter =====
}
