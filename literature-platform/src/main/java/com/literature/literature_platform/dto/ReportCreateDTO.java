package com.literature.literature_platform.dto;

/**
 * 提交举报的入参
 */
public class ReportCreateDTO {

    /** 被举报作品 ID */
    private Long articleId;

    /** 举报类型：AD 广告营销 / PORN 色情低俗 / COPYRIGHT 侵权抄袭 / ILLEGAL 违法违规 / OTHER 其他 */
    private String reasonType;

    /** 补充说明（选填，最多 500 字） */
    private String reasonDetail;

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public String getReasonType() {
        return reasonType;
    }

    public void setReasonType(String reasonType) {
        this.reasonType = reasonType;
    }

    public String getReasonDetail() {
        return reasonDetail;
    }

    public void setReasonDetail(String reasonDetail) {
        this.reasonDetail = reasonDetail;
    }
}
