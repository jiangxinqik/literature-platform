package com.literature.literature_platform.entity;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class Comment {
    private Long id;
    private Long articleId;
    private Long userId;
    private Long parentId;
    private Long replyToUserId;
    private String content;
    private Integer likeCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 非数据库字段（关联查询用）
    private String username;
    private String nickname;
    private String replyToUsername;
    private String replyToNickname;
    private List<Comment> children;

    // ========== getter/setter ==========
}
