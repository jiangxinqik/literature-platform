package com.literature.literature_platform.dto;

import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * 仪表盘统计数据 DTO
 */
@Data
public class DashboardDTO {

    // ===== 总览卡片 =====
    private Long totalUsers;          // 总用户数
    private Long totalArticles;       // 总作品数
    private Long totalComments;       // 总评论数
    private Long totalViews;          // 总浏览量

    // ===== 今日数据 =====
    private Long todayUsers;          // 今日新增用户
    private Long todayArticles;       // 今日新增作品

    // ===== 作品状态统计 =====
    private Map<String, Long> articleStatusCount;  // 各状态数量

    // ===== 近7天趋势 =====
    private List<String> dateLabels;              // 日期标签
    private List<Long> articleTrend;              // 每天发布数

    // ===== 分类分布 =====
    private List<CategoryStat> categoryStats;     // 各分类作品数

    // ===== 内部类：分类统计 =====
    @Data
    public static class CategoryStat {
        private String name;
        private Long count;

        public CategoryStat() {}

        public CategoryStat(String name, Long count) {
            this.name = name;
            this.count = count;
        }

    }

    // ===== getter/setter =====
}
