package com.literature.literature_platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentCreateDTO {

    @NotNull(message = "作品ID不能为空")
    private Long articleId;

    private Long parentId = 0L;  // 默认为顶级评论

    private Long replyToUserId;  // 回复给谁（可选）

    @NotBlank(message = "评论内容不能为空")
    private String content;

    // ========== getter/setter ==========
}
