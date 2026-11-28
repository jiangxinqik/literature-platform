package com.literature.literature_platform.dto;

import lombok.Data;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * 举报列表返回对象（管理端）
 *
 * <p>在 Report 的基础上补了作品标题、作品状态，以及三个给前端直接展示的中文文案
 * （reasonText / statusText / articleStatusText），避免前端再维护一份字典。</p>
 */
@Data
public class ReportVO {

    private Long id;
    private Long articleId;
    /** 被举报作品标题 */
    private String articleTitle;
    /** 被举报作品当前状态码 */
    private Integer articleStatus;
    /** 被举报作品当前状态文案 */
    private String articleStatusText;

    private Long reporterId;
    private String reporterName;

    /** 举报类型码：AD/PORN/COPYRIGHT/ILLEGAL/OTHER */
    private String reasonType;
    /** 举报类型中文 */
    private String reasonText;
    private String reasonDetail;

    /** 举报单状态：0 待处理 / 1 属实已下架 / 2 不属实已驳回 */
    private Integer status;
    private String statusText;

    private String handleRemark;
    private String handlerName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime handleTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

}
