package com.literature.literature_platform.constant;

/**
 * 业务码常量（2026-12 按《04 修改计划》G2 新增）
 *
 * <p>普通业务错误继续沿用与 HTTP 语义一致的 4xx：400 参数错、403 无权限、
 * 404 不存在、409 冲突……这里只放两类「同一个大类码下，前端还要分清楚该干什么」的细分码：
 * 前端按 {@code code} 分支，<b>不再比对 msg 里的中文文案</b>（改一句提示语不会让逻辑失效）。
 */
public final class BizCode {

    private BizCode() {
        // 常量类，禁止被 new
    }

    /**
     * 账号被禁用：HTTP 状态仍是 403（身份已知但被拒绝），
     * body 里的 code 单独用 4031，前端据此「清登录态并踢回登录页」。
     */
    public static final int ACCOUNT_DISABLED = 4031;

    /**
     * 重复举报：普通 409 仍然表示「重复点赞/收藏/分类重名」，
     * 重复举报单独用 4091，前端据此把举报按钮置为「已举报」。
     */
    public static final int REPORT_DUPLICATE = 4091;
}
