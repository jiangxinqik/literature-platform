package com.literature.literature_platform.service;

import com.literature.literature_platform.entity.Log;

import java.util.List;

public interface LogService {

    /**
     * 保存日志
     */
    void saveLog(Log log);

    /**
     * 分页查询日志
     */
    List<Log> getLogsByPage(int page, int size, String username, String operation, Integer status, String startTime, String endTime);

    /**
     * 统计日志数量
     */
    long countLogs(String username, String operation, Integer status, String startTime, String endTime);

    /**
     * 根据ID查询日志
     */
    Log getLogById(Long id);

    /**
     * 删除日志
     */
    void deleteLog(Long id);

    /**
     * 清空日志
     */
    void clearAllLogs();
}