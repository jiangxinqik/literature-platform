package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Log;
import com.literature.literature_platform.service.LogService;
import com.literature.literature_platform.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/log")
public class LogController {

    @Autowired
    private LogService logService;

    /**
     * 分页查询日志
     */
    @GetMapping("/list")
    public Result<PageResult<Log>> getLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {

        // 🆕 默认只显示最近 30 天
        if (startTime == null || startTime.isEmpty()) {
            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
            startTime = thirtyDaysAgo.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }

        List<Log> list = logService.getLogsByPage(page, size, username, operation, status, startTime, endTime);
        long total = logService.countLogs(username, operation, status, startTime, endTime);

        // 🆕 返回 PageResult（含 total + list）
        return Result.success(new PageResult<>(total, page, size, list));
    }

    /**
     * 获取日志详情
     */
    @GetMapping("/{id}")
    public Result<Log> getLogById(@PathVariable Long id) {
        Log log = logService.getLogById(id);
        if (log == null) {
            return Result.fail(404, "日志不存在");
        }
        return Result.success(log);
    }

    /**
     * 删除日志
     */
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('log:manage')")
    public Result<String> deleteLog(@PathVariable Long id) {
        logService.deleteLog(id);
        return Result.success("删除成功", null);
    }

    /**
     * 清空所有日志
     */
    @DeleteMapping("/clear")
    @PreAuthorize("hasAuthority('log:manage')")
    public Result<String> clearAllLogs() {
        logService.clearAllLogs();
        return Result.success("清空成功", null);
    }
}