package com.literature.literature_platform.dto;

import com.literature.literature_platform.entity.Chapter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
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
    // 🆕 审核原因 getter/setter
    // 🆕 连载字段 getter/setter
    public Integer getIsSerial() {
        return isSerial != null ? isSerial : 0;
    }
    private String withdrawType;
    // 🆕 推荐附加信息：仅推荐接口返回，其余接口为 null
    private String recommendReason;
    private Double recommendScore;
}
