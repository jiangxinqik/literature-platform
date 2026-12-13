package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.entity.Category;
import com.literature.literature_platform.exception.BusinessException;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.mapper.CategoryMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 分类 Service 单元测试。
 *
 * <p>不连数据库：Mapper 用 Mockito 假造，只验 Service 里的业务判断。
 * <p>F4 之后 add/update/delete 的失败一律抛 {@link BusinessException}（带 code），
 * 所以断言的是"抛了什么码"，不再是"返回 false"。
 */
@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private ArticleMapper articleMapper;

    @InjectMocks
    private CategoryServiceImpl service;

    @Test
    @DisplayName("新增重名分类 → 抛 409，且压根不执行 insert")
    void addDuplicateNameThrows409() {
        Category c = new Category();
        c.setName("科幻");
        when(categoryMapper.selectByName("科幻")).thenReturn(new Category());   // 假装库里已有

        BusinessException e = assertThrows(BusinessException.class, () -> service.addCategory(c));

        assertEquals(409, e.getCode().intValue());
        assertEquals("分类名称已存在", e.getMessage());
        verify(categoryMapper, never()).insert(any());                          // 断言：没写库
    }

    @Test
    @DisplayName("新增时没传状态 → 自动补成 1（启用）")
    void addFillsDefaultStatus() {
        Category c = new Category();
        c.setName("新分类");
        when(categoryMapper.selectByName("新分类")).thenReturn(null);
        when(categoryMapper.insert(any())).thenReturn(1);

        service.addCategory(c);

        assertEquals(1, c.getStatus());
    }

    @Test
    @DisplayName("改名撞上别人的名字 → 抛 409")
    void updateToOccupiedNameThrows409() {
        Category existing = new Category();
        existing.setId(1L);
        existing.setName("科幻");
        when(categoryMapper.selectById(1L)).thenReturn(existing);

        Category other = new Category();
        other.setId(2L);
        other.setName("武侠");
        when(categoryMapper.selectByName("武侠")).thenReturn(other);             // 名字被 2 号占了

        Category input = new Category();
        input.setId(1L);
        input.setName("武侠");

        BusinessException e = assertThrows(BusinessException.class, () -> service.updateCategory(input));
        assertEquals(409, e.getCode().intValue());
    }

    @Test
    @DisplayName("改名时查到自己不算冲突，且级联更新作品表")
    void updateSucceedsAndCascades() {
        Category existing = new Category();
        existing.setId(1L);
        existing.setName("科幻");
        when(categoryMapper.selectById(1L)).thenReturn(existing);
        when(categoryMapper.selectByName("科幻小说")).thenReturn(null);
        when(categoryMapper.update(any())).thenReturn(1);

        Category input = new Category();
        input.setId(1L);
        input.setName("科幻小说");

        service.updateCategory(input);

        // 改名成功 → 同一事务里把作品表里旧的分类名改成新的
        verify(articleMapper).updateArticleCategory("科幻", "科幻小说");
    }

    @Test
    @DisplayName("分类下还有作品 → 删不掉，抛 409")
    void deleteWithArticlesThrows409() {
        Category c = new Category();
        c.setId(1L);
        c.setName("科幻");
        when(categoryMapper.selectById(1L)).thenReturn(c);
        when(categoryMapper.countArticlesByCategory("科幻")).thenReturn(3);

        BusinessException e = assertThrows(BusinessException.class, () -> service.deleteCategory(1L));

        assertEquals(409, e.getCode().intValue());
        verify(categoryMapper, never()).deleteById(any());
    }

    @Test
    @DisplayName("删不存在的分类 → 抛 404")
    void deleteMissingThrows404() {
        when(categoryMapper.selectById(99L)).thenReturn(null);

        BusinessException e = assertThrows(BusinessException.class, () -> service.deleteCategory(99L));

        assertEquals(404, e.getCode().intValue());
    }

    @Test
    @DisplayName("插入影响 0 行 → 抛 500，而不是静默成功")
    void addReturns500WhenInsertAffectsNothing() {
        Category c = new Category();
        c.setName("新分类");
        when(categoryMapper.selectByName(anyString())).thenReturn(null);
        when(categoryMapper.insert(any())).thenReturn(0);

        BusinessException e = assertThrows(BusinessException.class, () -> service.addCategory(c));

        assertEquals(500, e.getCode().intValue());
    }
}
