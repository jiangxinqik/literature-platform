package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Category;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.mapper.CategoryMapper;
import com.literature.literature_platform.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Override
    public List<Category> getAllCategories() {
        return categoryMapper.selectAll();
    }

    @Override
    public List<Category> getEnabledCategories() {
        return categoryMapper.selectEnabled();
    }

    @Override
    public PageResult<Category> getCategoriesByPage(int pageNum, int pageSize) {
        int total = categoryMapper.countAll();
        PageResult<Category> page = new PageResult<>((long) total, pageNum, pageSize, new ArrayList<>());
        if (total == 0) {
            return page;
        }
        int offset = (pageNum - 1) * pageSize;
        page.setList(categoryMapper.selectByPage(offset, pageSize));
        return page;
    }

    @Override
    public Category getCategoryById(Long id) {
        return categoryMapper.selectById(id);
    }

    @Override
    public boolean addCategory(Category category) {
        // 检查分类名是否已存在
        Category existing = categoryMapper.selectByName(category.getName());
        if (existing != null) {
            return false;
        }
        // 默认启用
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        return categoryMapper.insert(category) > 0;
    }

    @Override
    @Transactional
    public boolean updateCategory(Category category) {
        // 检查分类是否存在
        Category existing = categoryMapper.selectById(category.getId());
        if (existing == null) {
            return false;
        }
        // 如果修改了名称，检查新名称是否已被其他分类使用
        boolean renamed = !existing.getName().equals(category.getName());
        if (renamed) {
            Category nameCheck = categoryMapper.selectByName(category.getName());
            if (nameCheck != null && !nameCheck.getId().equals(category.getId())) {
                return false;
            }
        }
        boolean updated = categoryMapper.update(category) > 0;
        // E6 方案 A：分类改名后，同一事务里级联更新作品表的 category 字段，避免"断裂"
        if (updated && renamed) {
            articleMapper.updateArticleCategory(existing.getName(), category.getName());
        }
        return updated;
    }

    @Override
    public boolean deleteCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            return false;
        }
        // 检查分类下是否有作品
        int count = categoryMapper.countArticlesByCategory(category.getName());
        if (count > 0) {
            return false;
        }
        return categoryMapper.deleteById(id) > 0;
    }
}