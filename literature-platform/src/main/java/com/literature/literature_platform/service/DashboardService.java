package com.literature.literature_platform.service;

import com.literature.literature_platform.dto.DashboardDTO;

public interface DashboardService {

    /**
     * 获取仪表盘统计数据
     */
    DashboardDTO getDashboardData();
}