package com.literature.literature_platform.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 导出 DTO（包含用户、作品、分类、日志）
 */
@Data
public class ExportDTO {

    // ==================== 用户导出 ====================
    @ColumnWidth(15)
    @Data
    public static class UserExport {
        @ExcelProperty("ID") private Long id;
        @ExcelProperty("用户名") private String username;
        @ExcelProperty("昵称") private String nickname;
        @ExcelProperty("邮箱") private String email;
        @ExcelProperty("角色") private String role;
        @ExcelProperty("状态") private String statusText;
        @ExcelProperty("注册时间") private LocalDateTime createTime;

    }

    // ==================== 作品导出 ====================
    @ColumnWidth(15)
    @Data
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

    }

    // ==================== 分类导出 ====================
    @ColumnWidth(15)
    @Data
    public static class CategoryExport {
        @ExcelProperty("ID") private Long id;
        @ExcelProperty("分类名称") private String name;
        @ExcelProperty("描述") private String description;
        @ExcelProperty("排序号") private Integer sortOrder;
        @ExcelProperty("状态") private String statusText;
        @ExcelProperty("创建时间") private LocalDateTime createTime;

    }

    // ==================== 🆕 日志导出 ====================
    @ColumnWidth(20)
    @Data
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

    }
}
