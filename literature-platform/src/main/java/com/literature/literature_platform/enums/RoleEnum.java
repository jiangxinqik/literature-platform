package com.literature.literature_platform.enums;

/**
 * 系统五角色枚举
 *
 * <p>⚠️ 2026.10.29 修正：原枚举定义为
 * SUPER_ADMIN / PLATFORM_ADMIN / CONTENT_OPERATOR / AUTHOR / READER，
 * 与实际数据库 sys_user.role 和全项目权限判断
 * （ADMIN / AUTHOR / AUDITOR / READER / GUEST）完全对不上，
 * 且 UserServiceImpl 用 RoleEnum.READER 设默认角色，属于"改了名但没同步"的历史遗留。
 * 现统一为实际在用的五个角色。</p>
 */
public enum RoleEnum {

    ADMIN("管理员", "拥有系统全部权限，可管理用户、分类、轮播图、导出数据"),
    AUTHOR("作者", "发布和管理自己的作品，可创建单篇或连载"),
    AUDITOR("审核员", "审核作品、下架违规内容、删除违规评论，不能管理用户"),
    READER("读者", "阅读作品、点赞、收藏、评论"),
    GUEST("游客", "免注册体验账号，仅可浏览，所有写操作均被拒绝");

    private final String name;
    private final String description;

    RoleEnum(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据角色代码获取枚举（不区分大小写）
     */
    public static RoleEnum fromValue(String value) {
        if (value == null) {
            return READER;
        }
        for (RoleEnum role : RoleEnum.values()) {
            if (role.name().equalsIgnoreCase(value.trim())) {
                return role;
            }
        }
        return READER; // 无法识别时默认返回读者，避免空指针
    }
}
