package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.DashboardDTO;
import com.literature.literature_platform.service.DashboardService;
import com.literature.literature_platform.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仪表盘统计 Controller
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/data")
    @PreAuthorize("permitAll()")
    public Result<DashboardDTO> getDashboardData() {
        System.out.println("========================================");
        System.out.println("📊 仪表盘接口被调用了！");

        DashboardDTO data = dashboardService.getDashboardData();

        System.out.println("📊 总用户数: " + data.getTotalUsers());
        System.out.println("📊 总作品数: " + data.getTotalArticles());
        System.out.println("📊 总评论数: " + data.getTotalComments());
        System.out.println("📊 总浏览量: " + data.getTotalViews());
        System.out.println("📊 今日新增用户: " + data.getTodayUsers());
        System.out.println("📊 今日新增作品: " + data.getTodayArticles());
        System.out.println("📊 状态统计: " + data.getArticleStatusCount());
        System.out.println("📊 分类统计: " + data.getCategoryStats());
        System.out.println("========================================");

        Result<DashboardDTO> result = Result.success(data);
        System.out.println("📊 返回结果 code: " + result.getCode());
        System.out.println("📊 返回结果 msg: " + result.getMsg());

        return result;
    }
}