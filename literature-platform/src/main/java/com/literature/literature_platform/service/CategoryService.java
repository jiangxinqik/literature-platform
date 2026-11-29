package com.literature.literature_platform.service;

import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Category;
import java.util.List;

public interface CategoryService {

    /**
     * 查询所有分类
     */
    List<Category> getAllCategories();

    /**
     * 查询所有启用的分类
     */
    List<Category> getEnabledCategories();

    /**
     * 分页查询分类
     */
    PageResult<Category> getCategoriesByPage(int pageNum, int pageSize);

    /**
     * 根据ID查询分类
     */
    Category getCategoryById(Long id);

    /**
     * 新增分类
     */
    boolean addCategory(Category category);

    /**
     * 更新分类
     */
    boolean updateCategory(Category category);

    /**
     * 删除分类
     */
    boolean deleteCategory(Long id);
}