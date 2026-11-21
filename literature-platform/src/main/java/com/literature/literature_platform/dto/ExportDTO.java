package com.literature.literature_platform.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

import java.time.LocalDateTime;

/**
 * 导出 DTO（包含用户、作品、分类、日志）
 */
public class ExportDTO {

    // ==================== 用户导出 ====================
    @ColumnWidth(15)
    public static class UserExport {
        @ExcelProperty("ID") private Long id;
        @ExcelProperty("用户名") private String username;
        @ExcelProperty("昵称") private String nickname;
        @ExcelProperty("邮箱") private String email;
        @ExcelProperty("角色") private String role;
        @ExcelProperty("状态") private String statusText;
        @ExcelProperty("注册时间") private LocalDateTime createTime;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getNickname() { return nickname; }
        public void setNickname(String nickname) { this.nickname = nickname; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getStatusText() { return statusText; }
        public void setStatusText(String statusText) { this.statusText = statusText; }
        public LocalDateTime getCreateTime() { return createTime; }
        public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    }

    // ==================== 作品导出 ====================
    @ColumnWidth(15)
    public static class ArticleExport {
        @ExcelProperty("ID") private Long id;
        @ExcelProperty("标题") private String title;
        @ExcelProperty("作者") private String authorName;
        @ExcelProperty("分类") private String category;
        @ExcelProperty("状态") private String statusText;
        @ExcelProperty("可见性") private String visibilityText;
        @ExcelProperty("浏览量") private Integer viewCount;
        @ExcelProperty("点赞数") private Integer likeCount;
        @ExcelProperty("收藏数") private Integer collectCount;
        @ExcelProperty("评论数") private Integer commentCount;
        @ExcelProperty("发布时间") private LocalDateTime publishTime;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getAuthorName() { return authorName; }
        public void setAuthorName(String authorName) { this.authorName = authorName; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getStatusText() { return statusText; }
        public void setStatusText(String statusText) { this.statusText = statusText; }
        public String getVisibilityText() { return visibilityText; }
        public void setVisibilityText(String visibilityText) { this.visibilityText = visibilityText; }
        public Integer getViewCount() { return viewCount; }
        public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
        public Integer getLikeCount() { return likeCount; }
        public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }
        public Integer getCollectCount() { return collectCount; }
        public void setCollectCount(Integer collectCount) { this.collectCount = collectCount; }
        public Integer getCommentCount() { return commentCount; }
        public void setCommentCount(Integer commentCount) { this.commentCount = commentCount; }
        public LocalDateTime getPublishTime() { return publishTime; }
        public void setPublishTime(LocalDateTime publishTime) { this.publishTime = publishTime; }
    }

    // ==================== 分类导出 ====================
    @ColumnWidth(15)
    public static class CategoryExport {
        @ExcelProperty("ID") private Long id;
        @ExcelProperty("分类名称") private String name;
        @ExcelProperty("描述") private String description;
        @ExcelProperty("排序号") private Integer sortOrder;
        @ExcelProperty("状态") private String statusText;
        @ExcelProperty("创建时间") private LocalDateTime createTime;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Integer getSortOrder() { return sortOrder; }
        public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
        public String getStatusText() { return statusText; }
        public void setStatusText(String statusText) { this.statusText = statusText; }
        public LocalDateTime getCreateTime() { return createTime; }
        public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    }

    // ==================== 🆕 日志导出 ====================
    @ColumnWidth(20)
    public static class LogExport {
        @ExcelProperty("ID") private Long id;
        @ExcelProperty("用户ID") private Long userId;
        @ExcelProperty("用户名") private String username;
        @ExcelProperty("操作类型") private String operation;
        @ExcelProperty("请求方法") private String method;
        @ExcelProperty("请求参数") private String params;
        @ExcelProperty("IP地址") private String ip;
        @ExcelProperty("状态") private String statusText;
        @ExcelProperty("错误信息") private String errorMsg;
        @ExcelProperty("耗时(ms)") private Long costTime;
        @ExcelProperty("操作时间") private LocalDateTime createTime;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getOperation() { return operation; }
        public void setOperation(String operation) { this.operation = operation; }
        public String getMethod() { return method; }
        public void setMethod(String method) { this.method = method; }
        public String getParams() { return params; }
        public void setParams(String params) { this.params = params; }
        public String getIp() { return ip; }
        public void setIp(String ip) { this.ip = ip; }
        public String getStatusText() { return statusText; }
        public void setStatusText(String statusText) { this.statusText = statusText; }
        public String getErrorMsg() { return errorMsg; }
        public void setErrorMsg(String errorMsg) { this.errorMsg = errorMsg; }
        public Long getCostTime() { return costTime; }
        public void setCostTime(Long costTime) { this.costTime = costTime; }
        public LocalDateTime getCreateTime() { return createTime; }
        public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    }
}