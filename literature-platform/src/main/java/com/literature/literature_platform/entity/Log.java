package com.literature.literature_platform.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 系统日志实体类
 */
@Data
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
}
