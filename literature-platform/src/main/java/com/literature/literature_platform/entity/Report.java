package com.literature.literature_platform.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 举报实体类
 *
 * <p>对应表 sys_report。设计要点：
 * ① 同一用户对同一作品只能举报一次（表上有唯一索引 uk_article_reporter）；
 * ② 举报本身不改变作品状态，只有审核员核实「属实」才走下架逻辑，
 *    所以 status 只描述举报单的处置结果，与 sys_article.status 解耦。</p>
 */
@Data
public class Report {

    /** 主键 */
    private Long id;
    /** 被举报作品 ID */
    private Long articleId;
    /** 举报人 ID */
    private Long reporterId;
    /** 举报人用户名（冗余存储，避免列表 JOIN 用户表） */
    private String reporterName;
    /** 举报类型：AD / PORN / COPYRIGHT / ILLEGAL / OTHER */
    private String reasonType;
    /** 补充说明 */
    private String reasonDetail;
    /** 0 待处理 / 1 举报属实已下架 / 2 举报不属实已驳回 */
    private Integer status;
    /** 处理备注 */
    private String handleRemark;
    /** 处理人 ID */
    private Long handlerId;
    /** 处理人用户名 */
    private String handlerName;
    /** 处理时间 */
    private LocalDateTime handleTime;
    /** 举报时间 */
    private LocalDateTime createTime;

}
