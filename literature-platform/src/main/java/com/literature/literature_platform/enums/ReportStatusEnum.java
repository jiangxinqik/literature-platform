package com.literature.literature_platform.enums;

/**
 * 举报单状态枚举
 *
 * <p>对应 sys_report.status。设计要点：举报状态只描述「举报单的处置结果」，
 * 与 sys_article.status 完全解耦——举报本身不改作品状态，
 * 只有审核员核实「属实」才走下架逻辑（作品进入 4 待编辑）。</p>
 */
public enum ReportStatusEnum {
    PENDING(0, "待处理"),
    CONFIRMED(1, "属实已下架"),
    REJECTED(2, "不属实已驳回");

    private final Integer code;
    private final String desc;

    ReportStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() { return code; }

    public String getDesc() { return desc; }

    /**
     * 按状态码取文案；未知码返回 null，由调用方决定兜底文案
     */
    public static String getDescByCode(Integer code) {
        for (ReportStatusEnum e : values()) {
            if (e.code.equals(code)) return e.desc;
        }
        return null;
    }
}
