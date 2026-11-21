package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.entity.Log;
import com.literature.literature_platform.mapper.LogMapper;
import com.literature.literature_platform.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogServiceImpl implements LogService {

    @Autowired
    private LogMapper logMapper;

    @Override
    public void saveLog(Log log) {
        logMapper.insert(log);
    }

    @Override
    public List<Log> getLogsByPage(int page, int size, String username, String operation, Integer status, String startTime, String endTime) {
        int offset = (page - 1) * size;
        return logMapper.findByPage(offset, size, username, operation, status, startTime, endTime);
    }

    @Override
    public long countLogs(String username, String operation, Integer status, String startTime, String endTime) {
        return logMapper.countByFilter(username, operation, status, startTime, endTime);
    }

    @Override
    public Log getLogById(Long id) {
        return logMapper.selectById(id);
    }

    @Override
    public void deleteLog(Long id) {
        logMapper.deleteById(id);
    }

    @Override
    public void clearAllLogs() {
        logMapper.deleteAll();
    }
}