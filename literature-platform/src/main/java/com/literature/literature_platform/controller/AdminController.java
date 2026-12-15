package com.literature.literature_platform.controller;

import com.alibaba.excel.EasyExcel;
import com.literature.literature_platform.dto.ExportDTO;
import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Article;
import com.literature.literature_platform.entity.Log;
import com.literature.literature_platform.entity.User;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.mapper.LogMapper;
import com.literature.literature_platform.mapper.UserMapper;
import com.literature.literature_platform.service.NotificationService;
import com.literature.literature_platform.util.Result;
import com.literature.literature_platform.util.LogAnnotation;
import com.literature.literature_platform.enums.ArticleStatusEnum;
import com.literature.literature_platform.enums.VisibilityEnum;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('ADMIN', 'AUDITOR')")
public class AdminController {

    private final UserMapper userMapper;
    private final ArticleMapper articleMapper;
    private final LogMapper logMapper;
    private final NotificationService notificationService;
    private final com.literature.literature_platform.service.UserService userService;

    public AdminController(UserMapper userMapper, ArticleMapper articleMapper, LogMapper logMapper, NotificationService notificationService,
                           com.literature.literature_platform.service.UserService userService) {
        this.userMapper = userMapper;
        this.articleMapper = articleMapper;
        this.logMapper = logMapper;
        this.notificationService = notificationService;
        this.userService = userService;
    }

    // ==================== 用户管理 ====================

    /**
     * 管理员新建用户（2026.10.30 新增）
     * 角色由管理员指定，密码 BCrypt 加密，用户名/邮箱查重
     */
    @PostMapping("/user")
    @LogAnnotation(value = "新建用户", operation = "CREATE")
    @PreAuthorize("hasAuthority('user:manage')")
    public Result<User> createUser(@RequestBody com.literature.literature_platform.dto.AdminCreateUserDTO dto) {
        User created = userService.createUserByAdmin(dto);
        return Result.success(created);
    }

    @GetMapping("/users")
    @PreAuthorize("hasAuthority('user:list')")
    public Result<PageResult<User>> getAllUsers(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status) {

        int pageNum = page != null ? page : 1;
        int pageSize = size != null ? size : 10;
        int offset = (pageNum - 1) * pageSize;

        List<User> users = userMapper.findByPage(offset, pageSize, keyword, role, status);
        // 🆕 清除密码字段，避免泄露密码哈希
        users.forEach(u -> u.setPassword(null));
        long total = userMapper.countByFilter(keyword, role, status);

        return Result.success(new PageResult<>(total, pageNum, pageSize, users));
    }

    @GetMapping("/users/export")
    @LogAnnotation(value = "导出用户列表", operation = "EXPORT")
    @PreAuthorize("hasAuthority('user:manage')")
    public void exportUsers(HttpServletResponse response) throws IOException {
        List<User> users = userMapper.findAll();

        List<ExportDTO.UserExport> list = users.stream().map(user -> {
            ExportDTO.UserExport dto = new ExportDTO.UserExport();
            dto.setId(user.getId());
            dto.setUsername(user.getUsername());
            dto.setNickname(user.getNickname());
            dto.setEmail(user.getEmail());
            dto.setRole(user.getRole());
            dto.setStatusText(user.getStatus() == 1 ? "启用" : "禁用");
            dto.setCreateTime(null);
            return dto;
        }).collect(Collectors.toList());

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("用户列表_" + LocalDate.now(), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), ExportDTO.UserExport.class)
                .sheet("用户列表")
                .doWrite(list);
    }

    @PutMapping("/user/{userId}/ban")
    @LogAnnotation(value = "禁用用户", operation = "UPDATE")
    @PreAuthorize("hasAuthority('user:ban')")
    public Result<String> banUser(@PathVariable Long userId) {
        userMapper.updateStatus(userId, 0);
        return Result.success("用户已禁用", null);
    }

    @PutMapping("/user/{userId}/unban")
    @LogAnnotation(value = "启用用户", operation = "UPDATE")
    @PreAuthorize("hasAuthority('user:ban')")
    public Result<String> unbanUser(@PathVariable Long userId) {
        userMapper.updateStatus(userId, 1);
        return Result.success("用户已启用", null);
    }

    @DeleteMapping("/user/{userId}")
    @LogAnnotation(value = "删除用户", operation = "DELETE")
    @PreAuthorize("hasAuthority('user:manage')")
    public Result<String> deleteUser(@PathVariable Long userId) {
        int rows = userMapper.deleteById(userId);
        if (rows == 0) {
            // 已删除或不存在：逻辑删除的 UPDATE 影响 0 行，不能一律回"已删除"
            return Result.fail(404, "用户不存在或已被删除");
        }
        return Result.success("用户已删除", null);
    }

    // ==================== 作品管理 ====================

    @GetMapping("/articles")
    public Result<PageResult<Article>> getAllArticles(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String novelType,
            @RequestParam(required = false) Integer status) {

        int pageNum = page != null ? page : 1;
        int pageSize = size != null ? size : 10;
        int offset = (pageNum - 1) * pageSize;

        List<Article> articles = articleMapper.findByPageWithDeleted(offset, pageSize, keyword, category, novelType, status);
        long total = articleMapper.countWithDeleted(keyword, category, novelType, status);

        return Result.success(new PageResult<>(total, pageNum, pageSize, articles));
    }

    @GetMapping("/articles/export")
    @LogAnnotation(value = "导出作品列表", operation = "EXPORT")
    public void exportArticles(HttpServletResponse response) throws IOException {
        List<Article> articles = articleMapper.findAllWithDeleted();

        List<ExportDTO.ArticleExport> list = articles.stream().map(article -> {
            ExportDTO.ArticleExport dto = new ExportDTO.ArticleExport();
            dto.setId(article.getId());
            dto.setTitle(article.getTitle());
            dto.setAuthorName(article.getAuthorName());
            dto.setCategory(article.getCategory() != null ? article.getCategory() : "未分类");
            dto.setStatusText(getStatusText(article.getStatus()));
            dto.setVisibilityText(getVisibilityText(article.getVisibility()));
            dto.setViewCount(article.getViewCount());
            dto.setLikeCount(article.getLikeCount());
            dto.setCollectCount(article.getCollectCount());
            dto.setCommentCount(article.getCommentCount());
            dto.setPublishTime(article.getPublishTime());
            return dto;
        }).collect(Collectors.toList());

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("作品列表_" + LocalDate.now(), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), ExportDTO.ArticleExport.class)
                .sheet("作品列表")
                .doWrite(list);
    }

    @PutMapping("/article/{articleId}/approve")
    @LogAnnotation(value = "审核通过作品", operation = "APPROVE")
    public Result<String> approveArticle(@PathVariable Long articleId) {
        // 🆕 校验作品是否存在，避免审核一个不存在的作品也返回成功
        Article article = articleMapper.findById(articleId);
        if (article == null) return Result.fail(404, "作品不存在");

        articleMapper.updateStatus(articleId, 1);
        articleMapper.updateWithdrawType(articleId, null);
        return Result.success("审核通过", null);
    }

    @PutMapping("/article/{articleId}/reject")
    @LogAnnotation(value = "审核拒绝作品", operation = "REJECT")
    public Result<String> rejectArticle(
            @PathVariable Long articleId,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = (body != null) ? body.get("reason") : null;
        Article article = articleMapper.findById(articleId);
        if (article == null) return Result.fail(404, "作品不存在");

        articleMapper.updateStatus(articleId, 4);
        articleMapper.updateWithdrawType(articleId, "AUDITOR");
        if (reason != null && !reason.trim().isEmpty()) {
            articleMapper.updateRejectReason(articleId, reason.trim());
        }
        notificationService.sendAuditNotification(
                article.getAuthorId(),
                articleId,
                article.getTitle(),
                reason
        );
        return Result.success("已拒绝，并通知作者", null);
    }

    @PutMapping("/article/{articleId}/withdraw")
    @LogAnnotation(value = "违规下架作品", operation = "UPDATE")
    public Result<String> withdrawArticle(
            @PathVariable Long articleId,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = (body != null) ? body.get("reason") : null;
        Article article = articleMapper.findById(articleId);
        if (article == null) return Result.fail(404, "作品不存在");

        articleMapper.updateStatus(articleId, 4);
        articleMapper.updateWithdrawType(articleId, "AUDITOR");
        if (reason != null && !reason.trim().isEmpty()) {
            articleMapper.updateRejectReason(articleId, reason.trim());
        }
        notificationService.sendAuditNotification(
                article.getAuthorId(),
                articleId,
                article.getTitle(),
                reason
        );
        return Result.success("已下架，并通知作者", null);
    }

    @DeleteMapping("/article/{articleId}")
    @PreAuthorize("hasAuthority('article:delete')")
    @LogAnnotation(value = "管理员删除作品", operation = "DELETE")
    public Result<String> deleteArticle(@PathVariable Long articleId) {
        articleMapper.deleteById(articleId);
        return Result.success("作品已删除", null);
    }

    // ==================== 日志导出 ====================

    @GetMapping("/logs/export")
    @LogAnnotation(value = "导出日志列表", operation = "EXPORT")
    @PreAuthorize("hasAuthority('log:manage')")
    public void exportLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            HttpServletResponse response) throws IOException {

        if (startTime == null || startTime.isEmpty()) {
            java.time.LocalDateTime thirtyDaysAgo = java.time.LocalDateTime.now().minusDays(30);
            startTime = thirtyDaysAgo.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }

        List<Log> logs = logMapper.findByFilter(username, operation, status, startTime, endTime);

        List<ExportDTO.LogExport> list = logs.stream().map(log -> {
            ExportDTO.LogExport dto = new ExportDTO.LogExport();
            dto.setId(log.getId());
            dto.setUserId(log.getUserId());
            dto.setUsername(log.getUsername());
            dto.setOperation(log.getOperation());
            dto.setMethod(log.getMethod());
            dto.setParams(log.getParams());
            dto.setIp(log.getIp());
            dto.setStatusText(log.getStatus() != null && log.getStatus() == 1 ? "成功" : "失败");
            dto.setErrorMsg(log.getErrorMsg());
            dto.setCostTime(log.getCostTime());
            dto.setCreateTime(log.getCreateTime());
            return dto;
        }).collect(Collectors.toList());

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("系统日志_" + LocalDate.now(), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), ExportDTO.LogExport.class)
                .sheet("系统日志")
                .doWrite(list);
    }

    // ==================== 辅助方法 ====================

    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        String desc = ArticleStatusEnum.getDescByCode(status);
        return desc != null ? desc : "未知";
    }

    private String getVisibilityText(String visibility) {
        if (visibility == null) return "未知";
        String desc = VisibilityEnum.getDescByCode(visibility);
        return desc != null ? desc : "未知";
    }
}