package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.dto.ReportHandleDTO;
import com.literature.literature_platform.dto.ReportVO;
import com.literature.literature_platform.service.ReportService;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.LogAnnotation;
import com.literature.literature_platform.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 举报管理接口（管理端）
 *
 * <p>两级鉴权：类级 hasAnyRole 管功能域准入（能不能进后台），
 * 方法级 hasAuthority 管细粒度权限（list / handle 可分别授予不同角色）。
 * 路径 /api/admin/report 已被 JwtAuthenticationFilter 的 isAdminOnlyPath 覆盖，
 * 非 ADMIN/AUDITOR 访问会在过滤器层被挡掉。</p>
 */
@RestController
@RequestMapping("/api/admin/report")
@PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
public class ReportAdminController {

    private final ReportService reportService;
    private final JwtUtil jwtUtil;

    public ReportAdminController(ReportService reportService, JwtUtil jwtUtil) {
        this.reportService = reportService;
        this.jwtUtil = jwtUtil;
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                return jwtUtil.getUserId(authHeader.substring(7));
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private String getCurrentUsername(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                return jwtUtil.getUsername(authHeader.substring(7));
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /**
     * 举报列表（可按状态筛选、按作品标题或举报人搜索）
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('report:list')")
    public Result<PageResult<ReportVO>> list(@RequestParam(required = false) Integer status,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(reportService.listAdmin(status, keyword, pageNum, pageSize));
    }

    /**
     * 待处理举报数（后台页签角标）
     */
    @GetMapping("/pending-count")
    @PreAuthorize("hasAuthority('report:list')")
    public Result<Integer> pendingCount() {
        return Result.success(reportService.countPending());
    }

    /**
     * 处理举报：approved=true 属实下架；false 不属实驳回
     */
    @PutMapping("/{id}/handle")
    @PreAuthorize("hasAuthority('report:handle')")
    @LogAnnotation(value = "处理举报", operation = "UPDATE")
    public Result<String> handle(@PathVariable Long id,
                                 @RequestBody(required = false) ReportHandleDTO dto,
                                 HttpServletRequest request) {
        Long handlerId = getCurrentUserId(request);
        if (handlerId == null) {
            return Result.fail(401, "请先登录");
        }
        if (dto == null || dto.getApproved() == null) {
            return Result.fail(400, "请选择处理结果（属实下架 / 不属实驳回）");
        }
        try {
            String msg = reportService.handle(id, dto, handlerId, getCurrentUsername(request));
            return Result.success(msg);
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            int code = (msg != null && msg.contains("不存在")) ? 404 : 409;
            return Result.fail(code, msg);
        }
    }
}
