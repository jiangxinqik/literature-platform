package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Category;
import com.literature.literature_platform.exception.BusinessException;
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
    public void addCategory(Category category) {
        // 先查后插：给出"名称已存在"这种精确提示。
        // 并发窗口由 sys_category 上的唯一索引 uk_category_name 兜底（见 F1），
        // 真撞车时 insert 抛 DuplicateKeyException，由全局异常处理器转成 409。
        if (categoryMapper.selectByName(category.getName()) != null) {
            throw new BusinessException(409, "分类名称已存在");
        }
        // 默认启用
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        if (categoryMapper.insert(category) <= 0) {
            throw new BusinessException(500, "添加失败");
        }
    }

    @Override
    @Transactional
    public void updateCategory(Category category) {
        // 检查分类是否存在
        Category existing = categoryMapper.selectById(category.getId());
        if (existing == null) {
            throw new BusinessException(404, "分类不存在");
        }
        // 如果修改了名称，检查新名称是否已被其他分类使用
        boolean renamed = !existing.getName().equals(category.getName());
        if (renamed) {
            Category nameCheck = categoryMapper.selectByName(category.getName());
            if (nameCheck != null && !nameCheck.getId().equals(category.getId())) {
                throw new BusinessException(409, "更新失败，分类名称已被其他分类占用");
            }
        }
        if (categoryMapper.update(category) <= 0) {
            throw new BusinessException(500, "更新失败");
        }
        // E6 方案 A：分类改名后，同一事务里级联更新作品表的 category 字段，避免"断裂"
        if (renamed) {
            articleMapper.updateArticleCategory(existing.getName(), category.getName());
        }
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }
        // 检查分类下是否有作品
        int count = categoryMapper.countArticlesByCategory(category.getName());
        if (count > 0) {
            throw new BusinessException(409, "该分类下还有作品，无法删除");
        }
        if (categoryMapper.deleteById(id) <= 0) {
            throw new BusinessException(500, "删除失败");
        }
    }
}