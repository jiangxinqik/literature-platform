package com.literature.literature_platform.dto;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘统计数据 DTO
 */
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
    public static class CategoryStat {
        private String name;
        private Long count;

        public CategoryStat() {}

        public CategoryStat(String name, Long count) {
            this.name = name;
            this.count = count;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Long getCount() { return count; }
        public void setCount(Long count) { this.count = count; }
    }

    // ===== getter/setter =====
    public Long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(Long totalUsers) { this.totalUsers = totalUsers; }

    public Long getTotalArticles() { return totalArticles; }
    public void setTotalArticles(Long totalArticles) { this.totalArticles = totalArticles; }

    public Long getTotalComments() { return totalComments; }
    public void setTotalComments(Long totalComments) { this.totalComments = totalComments; }

    public Long getTotalViews() { return totalViews; }
    public void setTotalViews(Long totalViews) { this.totalViews = totalViews; }

    public Long getTodayUsers() { return todayUsers; }
    public void setTodayUsers(Long todayUsers) { this.todayUsers = todayUsers; }

    public Long getTodayArticles() { return todayArticles; }
    public void setTodayArticles(Long todayArticles) { this.todayArticles = todayArticles; }

    public Map<String, Long> getArticleStatusCount() { return articleStatusCount; }
    public void setArticleStatusCount(Map<String, Long> articleStatusCount) { this.articleStatusCount = articleStatusCount; }

    public List<String> getDateLabels() { return dateLabels; }
    public void setDateLabels(List<String> dateLabels) { this.dateLabels = dateLabels; }

    public List<Long> getArticleTrend() { return articleTrend; }
    public void setArticleTrend(List<Long> articleTrend) { this.articleTrend = articleTrend; }

    public List<CategoryStat> getCategoryStats() { return categoryStats; }
    public void setCategoryStats(List<CategoryStat> categoryStats) { this.categoryStats = categoryStats; }
}