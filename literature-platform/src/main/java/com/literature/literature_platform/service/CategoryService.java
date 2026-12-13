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
     * 新增分类。
     *
     * @throws com.literature.literature_platform.exception.BusinessException
     *         409 名称已存在；500 插入失败
     */
    void addCategory(Category category);

    /**
     * 更新分类（改名时同事务级联更新作品表的 category 字段）。
     *
     * @throws com.literature.literature_platform.exception.BusinessException
     *         404 分类不存在；409 名称被其他分类占用；500 更新失败
     */
    void updateCategory(Category category);

    /**
     * 删除分类。
     *
     * @throws com.literature.literature_platform.exception.BusinessException
     *         404 分类不存在；409 分类下还有作品；500 删除失败
     */
    void deleteCategory(Long id);
}