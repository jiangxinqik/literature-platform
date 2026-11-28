package com.literature.literature_platform.dto;

import java.util.List;
import lombok.Data;

@Data
public class PageResult<T> {
    private Long total;
    private Integer pageNum;
    private Integer pageSize;
    private Integer totalPages;
    private List<T> list;

    public PageResult() {}

    public PageResult(Long total, Integer pageNum, Integer pageSize, List<T> list) {
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.list = list;
        this.totalPages = (int) Math.ceil((double) total / pageSize);
    }

}
