package com.literature.literature_platform.dto;

import lombok.Data;

@Data
public class ArticleListDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String keyword;
    private String category;
    private String novelType;
    private Integer status;
    private String visibility;
    private Long authorId;
    private String sortBy = "publish_time";
    private String sortOrder = "DESC";

}
