package com.literature.literature_platform.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 消息通知实体类
 */
@Data
public class Notification {

    private Long id;
    private Long userId;           // 接收消息的用户ID
    private String type;           // 消息类型：SYSTEM/COMMENT/REPLY/LIKE/COLLECT
    private String title;          // 消息标题
    private String content;        // 消息内容
    private Long sourceId;         // 来源ID（作品ID/评论ID等）
    private Long sourceUserId;     // 触发消息的用户ID
    private String sourceUserName; // 触发消息的用户名
    private Integer isRead;        // 是否已读：0-未读，1-已读
    private LocalDateTime createTime;

    // ===== getter/setter =====
}
