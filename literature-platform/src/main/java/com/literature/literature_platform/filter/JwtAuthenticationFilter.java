package com.literature.literature_platform.filter;

import com.literature.literature_platform.entity.User;
import com.literature.literature_platform.mapper.UserMapper;
import com.literature.literature_platform.service.PermissionService;
import com.literature.literature_platform.util.JwtUtil;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final PermissionService permissionService;
    private final UserMapper userMapper;   // 🆕 新增

    // 🆕 构造函数加 UserMapper
    public JwtAuthenticationFilter(JwtUtil jwtUtil,
                                   PermissionService permissionService,
                                   UserMapper userMapper) {
        this.jwtUtil = jwtUtil;
        this.permissionService = permissionService;
        this.userMapper = userMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        System.out.println("🔥🔥🔥 JwtAuthenticationFilter 被触发了！请求路径: " + requestURI);

        // ========== 第一步：无条件放行无需认证的公开接口 ==========
        // 说明：登录/注册/游客登录、静态资源、以及所有 GET 类公开读接口可匿名访问；
        // 其余写操作和管理接口在后续步骤统一做登录与角色校验。
        if (requestURI.startsWith("/api/user/login") ||
                requestURI.startsWith("/api/user/register") ||
                requestURI.startsWith("/api/user/guest") ||
                requestURI.startsWith("/uploads/")) {
            System.out.println("⏭️ 无条件放行接口: " + requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        // ========== OPTIONS 预检请求 ==========
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            System.out.println("⏭️ OPTIONS 预检请求，放行！");
            filterChain.doFilter(request, response);
            return;
        }

        // ========== 第二步：鉴权 ==========
        // 判断当前请求是否需要登录/特定角色
        String method = request.getMethod();

        // 公开只读接口（GET）可直接放行给游客
        if ("GET".equalsIgnoreCase(method) && isPublicReadPath(requestURI)) {
            // 仍尝试解析 token（便于后续业务拿到当前用户，如浏览量、个性化推荐）
            tryResolveToken(request);
            filterChain.doFilter(request, response);
            return;
        }

        // ===== 获取 Authorization 头 =====
        String authHeader = request.getHeader("Authorization");

        // 没有 Authorization 头 → 需要登录的接口返回 401
        if (authHeader == null || authHeader.isEmpty()) {
            System.out.println("❌ 没有 Authorization 头，返回 401");
            writeUnauthorized(response, "请先登录");
            return;
        }

        // 格式不对 → 401
        if (!authHeader.startsWith("Bearer ")) {
            System.out.println("❌ Authorization 头格式不对: " + authHeader);
            writeUnauthorized(response, "登录状态无效，请重新登录");
            return;
        }

        String token = authHeader.substring(7);

        // ========== 解析 Token ==========
        try {
            String username = jwtUtil.getUsername(token);
            String role = jwtUtil.getRole(token);

            if (username == null) {
                System.out.println("❌ Token 中无用户名，返回 401");
                writeUnauthorized(response, "登录状态无效，请重新登录");
                return;
            }

            // 🆕 查数据库校验用户状态
            User user = userMapper.selectByUsername(username);
            if (user == null) {
                System.out.println("❌ 用户不存在，返回 401");
                writeUnauthorized(response, "用户不存在，请重新登录");
                return;
            }
            if (user.getStatus() != null && user.getStatus() == 0) {
                System.out.println("❌ 用户已被禁用，返回 403");
                writeForbidden(response, "账号已被禁用，请联系管理员");
                return;
            }

            Set<String> permissions = permissionService.getPermissionsByRole(role);
            System.out.println("✅ 用户: " + username + ", 角色: " + role + ", 权限: " + permissions);

            List<SimpleGrantedAuthority> authorities = new ArrayList<>();
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
            permissions.forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));

            UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                    .username(username)
                    .password("")
                    .authorities(authorities)
                    .build();

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
            System.out.println("✅ SecurityContext 已设置认证信息");

            // ========== 第三步：路径级角色校验 ==========
            if (isAdminOnlyPath(requestURI) && !isAdminOrAuditor(role)) {
                System.out.println("❌ 角色 " + role + " 无权访问后台接口: " + requestURI);
                writeForbidden(response, "无权限访问该接口");
                return;
            }

            filterChain.doFilter(request, response);

        } catch (ExpiredJwtException e) {
            // Token 过期 → 返回 401
            System.out.println("❌ JWT 已过期，返回 401");
            writeUnauthorized(response, "登录已过期，请重新登录");
            return;

        } catch (Exception e) {
            // 其他解析失败（伪造/格式错）→ 返回 401
            System.out.println("❌ JWT 解析失败，返回 401: " + e.getMessage());
            writeUnauthorized(response, "登录状态无效，请重新登录");
            return;
        }
    }

    /**
     * 🆕 判断是否为公开只读路径（GET 且无需登录）
     */
    private boolean isPublicReadPath(String uri) {
        return uri.startsWith("/api/article/") ||
                uri.startsWith("/api/category/") ||
                uri.startsWith("/api/banner/") ||
                uri.startsWith("/api/comment/") ||
                uri.startsWith("/api/chapter/") ||
                uri.startsWith("/api/recommend/") ||
                uri.startsWith("/api/collect/") ||
                uri.startsWith("/api/like/") ||
                uri.startsWith("/api/dashboard/");
    }

    /**
     * 🆕 判断是否为仅管理员/审核员可访问的后台接口
     */
    private boolean isAdminOnlyPath(String uri) {
        return uri.startsWith("/api/admin/") ||
                uri.startsWith("/api/log/");
    }

    /**
     * 🆕 判断角色是否为管理员或审核员
     */
    private boolean isAdminOrAuditor(String role) {
        return "ADMIN".equals(role) || "AUDITOR".equals(role);
    }

    /**
     * 🆕 尝试解析 token 但不强制（用于公开 GET 接口获取当前用户）
     */
    private void tryResolveToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return;
        }
        String token = authHeader.substring(7);
        try {
            String username = jwtUtil.getUsername(token);
            String role = jwtUtil.getRole(token);
            if (username == null) return;
            User user = userMapper.selectByUsername(username);
            if (user == null || (user.getStatus() != null && user.getStatus() == 0)) return;
            Set<String> permissions = permissionService.getPermissionsByRole(role);
            List<SimpleGrantedAuthority> authorities = new ArrayList<>();
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
            permissions.forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));
            UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                    .username(username).password("").authorities(authorities).build();
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception ignored) {
            // 公开接口 token 解析失败不阻断
        }
    }

    /**
     * 返回 401 的 JSON 响应
     */
    private void writeUnauthorized(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        String json = "{\"code\":401,\"msg\":\"" + msg + "\",\"data\":null}";
        response.getWriter().write(json);
    }

    /**
     * 🆕 返回 403 的 JSON 响应
     */
    private void writeForbidden(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);  // 403
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        String json = "{\"code\":403,\"msg\":\"" + msg + "\",\"data\":null}";
        response.getWriter().write(json);
    }
}