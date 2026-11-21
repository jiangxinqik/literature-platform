package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.dto.DashboardDTO;
import com.literature.literature_platform.mapper.*;
import com.literature.literature_platform.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public DashboardDTO getDashboardData() {
        DashboardDTO dto = new DashboardDTO();

        // ===== 1. 总览数据 =====
        // 总用户数（未删除的）
        Long totalUsers = userMapper.countAll();
        dto.setTotalUsers(totalUsers);

        // 总作品数（未删除的）
        Long totalArticles = articleMapper.countAll();
        dto.setTotalArticles(totalArticles);

        // 总评论数
        Long totalComments = commentMapper.countAll();
        dto.setTotalComments(totalComments);

        // 总浏览量（所有作品浏览量之和）
        Long totalViews = articleMapper.sumViewCount();
        dto.setTotalViews(totalViews);

        // ===== 2. 今日数据 =====
        LocalDate today = LocalDate.now();
        Long todayUsers = userMapper.countByDate(today);
        dto.setTodayUsers(todayUsers);

        Long todayArticles = articleMapper.countByDate(today);
        dto.setTodayArticles(todayArticles);

        // ===== 3. 作品状态统计 =====
        List<Map<String, Object>> statusStats = articleMapper.countByStatus();
        Map<String, Long> statusMap = statusStats.stream()
                .collect(Collectors.toMap(
                        item -> (String) item.get("status_label"),
                        item -> (Long) item.get("count")
                ));
        dto.setArticleStatusCount(statusMap);

        // ===== 4. 近7天趋势 =====
        List<String> dateLabels = new ArrayList<>();
        List<Long> articleTrend = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            dateLabels.add(date.format(formatter));
            Long count = articleMapper.countByDate(date);
            articleTrend.add(count);
        }
        dto.setDateLabels(dateLabels);
        dto.setArticleTrend(articleTrend);

        // ===== 5. 分类分布 =====
        List<Map<String, Object>> categoryStats = articleMapper.countByCategory();
        List<DashboardDTO.CategoryStat> categoryStatList = categoryStats.stream()
                .map(item -> new DashboardDTO.CategoryStat(
                        (String) item.get("category"),
                        (Long) item.get("count")
                ))
                .collect(Collectors.toList());
        dto.setCategoryStats(categoryStatList);

        return dto;
    }
}