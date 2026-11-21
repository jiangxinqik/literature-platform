package com.literature.literature_platform.entity;

import java.time.LocalDateTime;

/**
 * 系统日志实体类
 */
public class Log {

    private Long id;
    private Long userId;           // 操作用户ID
    private String username;       // 操作用户名
    private String operation;      // 操作类型：LOGIN/LOGOUT/CREATE/UPDATE/DELETE/LIKE/COLLECT/COMMENT/APPROVE/REJECT
    private String method;         // 请求方法
    private String params;         // 请求参数
    private String ip;             // IP地址
    private String userAgent;      // 浏览器信息
    private Integer status;        // 状态：0-失败，1-成功
    private String errorMsg;       // 错误信息
    private Long costTime;         // 耗时（毫秒）
    private LocalDateTime createTime;

    // ===== getter/setter =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String getParams() { return params; }
    public void setParams(String params) { this.params = params; }

    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }

    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public String getErrorMsg() { return errorMsg; }
    public void setErrorMsg(String errorMsg) { this.errorMsg = errorMsg; }

    public Long getCostTime() { return costTime; }
    public void setCostTime(Long costTime) { this.costTime = costTime; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}