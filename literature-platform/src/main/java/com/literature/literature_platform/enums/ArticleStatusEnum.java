package com.literature.literature_platform.enums;

/**
 * 作品状态枚举
 *
 * <p>⚠️ 2026.10.29 修正：原枚举把状态 4 定义为 REJECTED("已拒绝")，
 * 但新的状态机里 4 实际表示"待编辑"（作者被下架/拒绝后需修改再提交），
 * 且状态 2（已撤回）已废弃，作者主动下架直接进 4。
 * 前端 MyArticles.vue 的筛选下拉与状态标签也都用"待编辑"，此处统一。</p>
 */
public enum ArticleStatusEnum {
    DRAFT(0, "草稿"),
    PUBLISHED(1, "已发布"),
    /** 已废弃：作者主动下架现在直接进 4（待编辑），保留仅为兼容历史数据 */
    WITHDRAWN(2, "已撤回"),
    REVIEWING(3, "审核中"),
    PENDING_EDIT(4, "待编辑");

    private final Integer code;
    private final String desc;

    ArticleStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() { return code; }
    public String getDesc() { return desc; }

    public static String getDescByCode(Integer code) {
        for (ArticleStatusEnum e : values()) {
            if (e.code.equals(code)) return e.desc;
        }
        return null;
    }
}