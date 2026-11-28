package com.literature.literature_platform.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 章节实体类
 */
@Data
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
}
