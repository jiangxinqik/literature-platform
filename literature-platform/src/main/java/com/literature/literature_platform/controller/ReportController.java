package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.ReportCreateDTO;
import com.literature.literature_platform.service.ReportService;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.LogAnnotation;
import com.literature.literature_platform.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

/**
 * 举报接口（用户侧）
 *
 * <p>路径 /api/report 不在 /api/admin/ 下，不受 JwtAuthenticationFilter 的后台路径拦截，
 * 所以登录态、游客态由本类自己判断。</p>
 */
@RestController
@RequestMapping("/api/report")
public class ReportController {

    private final ReportService reportService;
    private final JwtUtil jwtUtil;

    public ReportController(ReportService reportService, JwtUtil jwtUtil) {
        this.reportService = reportService;
        this.jwtUtil = jwtUtil;
    }

    private String getToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        try {
            String token = getToken(request);
            return token == null ? null : jwtUtil.getUserId(token);
        } catch (Exception e) {
            return null;
        }
    }

    private String getCurrentUserRole(HttpServletRequest request) {
        try {
            String token = getToken(request);
            return token == null ? null : jwtUtil.getRole(token);
        } catch (Exception e) {
            return null;
        }
    }

    private String getCurrentUsername(HttpServletRequest request) {
        try {
            String token = getToken(request);
            return token == null ? null : jwtUtil.getUsername(token);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 提交举报
     */
    @LogAnnotation(value = "举报作品", operation = "CREATE")
    @PostMapping
    public Result<String> submit(@RequestBody ReportCreateDTO dto, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录后再举报");
        }
        String role = getCurrentUserRole(request);
        if ("GUEST".equals(role)) {
            return Result.fail(403, "游客不能举报，请先注册登录");
        }
        try {
            reportService.submitReport(dto, userId, getCurrentUsername(request));
            return Result.success("举报已提交，我们会尽快核实处理");
        } catch (RuntimeException e) {
            return Result.fail(mapCode(e.getMessage()), e.getMessage());
        }
    }

    /**
     * 查询当前用户是否已举报过该作品（前端用来把按钮置为「已举报」）
     */
    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam Long articleId, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.success(false);
        }
        return Result.success(reportService.isReported(articleId, userId));
    }

    /**
     * 已举报 → 409（状态冲突），不存在 → 404，其余按参数问题 400
     */
    private Integer mapCode(String msg) {
        if (msg == null) {
            return 400;
        }
        if (msg.contains("已经举报")) {
            return 409;
        }
        if (msg.contains("不存在")) {
            return 404;
        }
        return 400;
    }
}
