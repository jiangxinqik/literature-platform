package com.literature.literature_platform.constant;

import java.util.List;

/**
 * 请求路径常量。
 *
 * <p><b>为什么要收拢</b>：这些前缀原来散落在 {@code JwtAuthenticationFilter} 的
 * {@code startsWith("...")} 里，改一个路径要在方法里找，且"公开读接口"和"后台接口"
 * 两类判断混在一起，很容易加了新接口忘了登记。
 *
 * <p><b>三层授权的关系</b>（答辩可以直接这么讲）：
 * <ol>
 *   <li>URL 级：{@code SecurityConfig} 白名单放行 + {@code anyRequest().authenticated()}，
 *       默认拒绝，漏配的接口不会被悄悄放行；</li>
 *   <li>过滤器级（本类）：按前缀粗筛，只负责"明显不该进来的"和"公开可读的"；</li>
 *   <li>方法级：{@code @PreAuthorize} 按角色/权限码判断，<b>这才是主闸</b>。</li>
 * </ol>
 *
 * <p><b>注意</b>：本类的两张表必须与 {@code SecurityConfig} 里的 requestMatchers 保持一致，
 * 加新前缀时两边一起改，否则会出现"过滤器放行了、Security 拦了"或者反过来的诡异现象。
 */
public final class PathConstants {

    private PathConstants() {
    }

    /** 无条件放行：登录、注册、游客登录、静态上传文件 */
    public static final List<String> PUBLIC_PATHS = List.of(
            "/api/user/login",
            "/api/user/register",
            "/api/user/guest",
            "/uploads/"
    );

    /** 公开只读接口（GET 可匿名访问，但会尝试解析 Token 以便个性化） */
    public static final List<String> PUBLIC_READ_PREFIXES = List.of(
            "/api/article/",
            "/api/category/",
            "/api/banner/",
            "/api/comment/",
            "/api/chapter/",
            "/api/recommend/",
            "/api/collect/",
            "/api/like/",
            "/api/dashboard/"
    );

    /** 仅管理员/审核员可访问的后台接口前缀 */
    public static final List<String> ADMIN_ONLY_PREFIXES = List.of(
            "/api/admin/",
            "/api/log/"
    );

    /** 是否命中前缀列表 */
    public static boolean matchesAny(String uri, List<String> prefixes) {
        if (uri == null) {
            return false;
        }
        for (String prefix : prefixes) {
            if (uri.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }
}
