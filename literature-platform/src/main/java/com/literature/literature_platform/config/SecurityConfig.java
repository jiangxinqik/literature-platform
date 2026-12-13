package com.literature.literature_platform.config;

import com.literature.literature_platform.filter.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * 安全配置。
 *
 * <p><b>三层授权</b>（F2/F3 之后）：
 * <ol>
 *   <li>URL 级（本类）：白名单放行 + {@code anyRequest().authenticated()} 兜底；</li>
 *   <li>过滤器级（{@link JwtAuthenticationFilter}）：解析 Token、写 SecurityContext、查用户是否被禁用、
 *       按路径前缀粗筛后台接口；</li>
 *   <li>方法级（{@code @PreAuthorize}）：按角色 / 权限码判断，<b>这是主闸</b>。</li>
 * </ol>
 *
 * <p><b>为什么不再是 {@code anyRequest().permitAll()}</b>：那样 URL 这一层等于没配，
 * 新加一个接口只要「不在路径表里 + 忘了写 @PreAuthorize + 不是 GET」就是裸奔。
 * 改成白名单后，默认拒绝，漏配表现为 401/403 而不是悄悄放行。
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(httpBasic -> httpBasic.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // ① 无条件公开：登录 / 注册 / 游客登录 / 上传的静态文件 / 错误页
                        //    /error 必须放行：否则异常转发到 /error 时会被再拦一次，变成 403 盖住真实错误
                        .requestMatchers("/api/user/login", "/api/user/register", "/api/user/guest",
                                "/uploads/**", "/error").permitAll()
                        // ② CORS 预检：浏览器发 OPTIONS 时不带 Authorization，必须放行
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // ③ 公开只读：GET 可匿名访问，与 PathConstants.PUBLIC_READ_PREFIXES 一一对应
                        //    （少写一个前缀，未登录访客访问首页/详情就会 403）
                        .requestMatchers(HttpMethod.GET,
                                "/api/article/**", "/api/category/**", "/api/banner/**",
                                "/api/comment/**", "/api/chapter/**", "/api/recommend/**",
                                "/api/collect/**", "/api/like/**", "/api/dashboard/**").permitAll()
                        // ④ 其余一律要求已认证：写操作、后台接口、用户中心
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 跨域配置：<b>全项目只保留这一份</b>。
     * <p>Spring Security 的 CORS 过滤器跑在 MVC 之前，所以原来那份 {@code CorsConfig}
     * （WebMvcConfigurer 方式）从来没生效过，已删除。以后要加域名/端口，只改这里。
     * <p>用 {@code setAllowedOriginPatterns} 而不是 {@code setAllowedOrigins}，
     * 是为了支持带端口的通配写法，同时仍能配合 {@code allowCredentials(true)}。
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // 前端 Vite 开发服务器。localhost 和 127.0.0.1 是两种不同的 Origin，两个都要列
        configuration.setAllowedOriginPatterns(Arrays.asList(
                "http://localhost:5173",
                "http://127.0.0.1:5173"
        ));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
