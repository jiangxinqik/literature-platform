package com.literature.literature_platform.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 当前登录用户的解析工具。
 *
 * <p><b>为什么需要它</b>：改造前 9 个 Controller 各写了一份 {@code getCurrentUserId}，
 * 每份都从 Authorization 头重新解析一遍 JWT。而 {@code JwtAuthenticationFilter}
 * 其实已经解析过了——一个请求解析两次 Token，纯属浪费，还留下 9 份容易走样的副本。
 *
 * <p><b>现在怎么取</b>：过滤器认证成功后会把结果挂到 request 属性上
 * （{@link #ATTR_USER_ID} / {@link #ATTR_USER_ROLE}），这里优先读属性，一次请求只解析一次。
 *
 * <p><b>兜底</b>：如果属性不存在（比如过滤器对该路径直接放行了），仍回退到解析 Token，
 * 保证行为与改造前完全一致，不会因为少挂一个属性就全站 401。
 */
public final class CurrentUserUtil {

    /** 过滤器写入的用户 ID 属性名 */
    public static final String ATTR_USER_ID = "userId";

    /** 过滤器写入的用户角色属性名 */
    public static final String ATTR_USER_ROLE = "userRole";

    /** 过滤器写入的用户名属性名 */
    public static final String ATTR_USER_NAME = "username";

    private CurrentUserUtil() {
    }

    /**
     * 取当前登录用户 ID，未登录返回 {@code null}（不抛异常，调用方用它判 401）。
     */
    public static Long getUserId(HttpServletRequest request, JwtUtil jwtUtil) {
        Object cached = request.getAttribute(ATTR_USER_ID);
        if (cached instanceof Long userId) {
            return userId;
        }
        return parseUserId(request, jwtUtil);
    }

    /**
     * 取当前登录用户角色，未登录或 Token 非法返回 {@code null}。
     */
    public static String getRole(HttpServletRequest request, JwtUtil jwtUtil) {
        Object cached = request.getAttribute(ATTR_USER_ROLE);
        if (cached instanceof String role) {
            return role;
        }
        return parseRole(request, jwtUtil);
    }

    /**
     * 取当前登录用户名，未登录或 Token 非法返回 {@code null}。
     */
    public static String getUsername(HttpServletRequest request, JwtUtil jwtUtil) {
        Object cached = request.getAttribute(ATTR_USER_NAME);
        if (cached instanceof String username) {
            return username;
        }
        String token = tokenOf(request);
        if (token == null) {
            return null;
        }
        try {
            return jwtUtil.getUsername(token);
        } catch (Exception e) {
            return null;
        }
    }

    private static Long parseUserId(HttpServletRequest request, JwtUtil jwtUtil) {
        String token = tokenOf(request);
        if (token == null) {
            return null;
        }
        try {
            return jwtUtil.getUserId(token);
        } catch (Exception e) {
            // 游客访问或 Token 过期都走这里，属正常情况，不打印日志
            return null;
        }
    }

    private static String parseRole(HttpServletRequest request, JwtUtil jwtUtil) {
        String token = tokenOf(request);
        if (token == null) {
            return null;
        }
        try {
            return jwtUtil.getRole(token);
        } catch (Exception e) {
            return null;
        }
    }

    private static String tokenOf(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
