package com.literature.literature_platform.entity;

import java.time.LocalDateTime;

/**
 * 消息通知实体类
 */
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
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Long getSourceId() { return sourceId; }
    public void setSourceId(Long sourceId) { this.sourceId = sourceId; }

    public Long getSourceUserId() { return sourceUserId; }
    public void setSourceUserId(Long sourceUserId) { this.sourceUserId = sourceUserId; }

    public String getSourceUserName() { return sourceUserName; }
    public void setSourceUserName(String sourceUserName) { this.sourceUserName = sourceUserName; }

    public Integer getIsRead() { return isRead; }
    public void setIsRead(Integer isRead) { this.isRead = isRead; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}