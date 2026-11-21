package com.literature.literature_platform.dto;

/**
 * 审核员处理举报的入参
 */
public class ReportHandleDTO {

    /**
     * 举报是否属实：
     * true  → 属实，作品下架（status=4 待编辑），并通知作者与举报人
     * false → 不属实，仅驳回举报单，作品不受影响
     */
    private Boolean approved;

    /** 处理备注（属实下架时会作为下架原因传给作者） */
    private String remark;

    public Boolean getApproved() {
        return approved;
    }

    public void setApproved(Boolean approved) {
        this.approved = approved;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
