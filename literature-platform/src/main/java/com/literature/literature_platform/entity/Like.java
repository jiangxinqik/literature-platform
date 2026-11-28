package com.literature.literature_platform.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 点赞实体类
 */
@Data
public class Like {

    private Long id;
    private Long userId;
    private Long articleId;
    private LocalDateTime createTime;

}