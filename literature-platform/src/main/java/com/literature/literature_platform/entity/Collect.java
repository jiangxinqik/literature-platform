package com.literature.literature_platform.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收藏实体类
 */
@Data
public class Collect {

    private Long id;
    private Long userId;
    private Long articleId;
    private LocalDateTime createTime;

}