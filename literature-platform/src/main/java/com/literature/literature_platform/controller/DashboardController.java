package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.DashboardDTO;
import com.literature.literature_platform.service.DashboardService;
import com.literature.literature_platform.util.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger log = LoggerFactory.getLogger(DashboardController.class);

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/data")
    @PreAuthorize("permitAll()")
    public Result<DashboardDTO> getDashboardData() {
        DashboardDTO data = dashboardService.getDashboardData();

        // 统计结果只在排查问题时需要，用 debug 级别；生产默认 INFO 不会打印
        log.debug("仪表盘数据: 用户={}, 作品={}, 评论={}, 浏览={}, 今日新增用户={}, 今日新增作品={}",
                data.getTotalUsers(), data.getTotalArticles(), data.getTotalComments(),
                data.getTotalViews(), data.getTodayUsers(), data.getTodayArticles());

        return Result.success(data);
    }
}
