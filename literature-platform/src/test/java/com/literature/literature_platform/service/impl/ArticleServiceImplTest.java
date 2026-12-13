package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.dto.ArticleUpdateDTO;
import com.literature.literature_platform.entity.Article;
import com.literature.literature_platform.exception.BusinessException;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.mapper.ChapterMapper;
import com.literature.literature_platform.mapper.UserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 文章 Service 单元测试：只测「谁能改谁的作品」这条规则。
 *
 * <p>越权是这类项目最常见的坑，所以把 404 / 403 / 正常 三条路径都锁住。
 */
@ExtendWith(MockitoExtension.class)
class ArticleServiceImplTest {

    @Mock
    private ArticleMapper articleMapper;

    @Mock
    private ChapterMapper chapterMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private ArticleServiceImpl service;

    private Article articleOf(Long authorId) {
        Article a = new Article();
        a.setId(1L);
        a.setAuthorId(authorId);
        a.setTitle("原标题");
        a.setStatus(1);
        return a;
    }

    @Test
    @DisplayName("作品不存在（含已被逻辑删除）→ 抛 404")
    void updateMissingArticleThrows404() {
        when(articleMapper.findById(1L)).thenReturn(null);

        ArticleUpdateDTO dto = new ArticleUpdateDTO();
        dto.setId(1L);

        BusinessException e = assertThrows(BusinessException.class,
                () -> service.updateArticle(dto, 7L, "AUTHOR"));

        assertEquals(404, e.getCode().intValue());
    }

    @Test
    @DisplayName("非作者、非管理员、非审核员 → 抛 403，且不写库")
    void updateOthersArticleThrows403() {
        when(articleMapper.findById(1L)).thenReturn(articleOf(2L));    // 作品属于 2 号

        ArticleUpdateDTO dto = new ArticleUpdateDTO();
        dto.setId(1L);
        dto.setTitle("我要改别人的");

        BusinessException e = assertThrows(BusinessException.class,
                () -> service.updateArticle(dto, 7L, "AUTHOR"));

        assertEquals(403, e.getCode().intValue());
        verify(articleMapper, never()).update(any());
    }

    @Test
    @DisplayName("作者本人可以改自己的作品")
    void updateOwnArticleSucceeds() {
        Article a = articleOf(7L);
        when(articleMapper.findById(1L)).thenReturn(a);

        ArticleUpdateDTO dto = new ArticleUpdateDTO();
        dto.setId(1L);
        dto.setTitle("新标题");

        var vo = service.updateArticle(dto, 7L, "AUTHOR");

        assertEquals("新标题", vo.getTitle());
        assertEquals(Boolean.TRUE, vo.getCanEdit());     // 作者本人当然能编辑
        verify(articleMapper).update(any());
    }

    @Test
    @DisplayName("审核员也能改别人的作品（审核流程需要）")
    void auditorCanUpdateOthersArticle() {
        when(articleMapper.findById(1L)).thenReturn(articleOf(2L));

        ArticleUpdateDTO dto = new ArticleUpdateDTO();
        dto.setId(1L);
        dto.setTitle("审核员改的");

        var vo = service.updateArticle(dto, 99L, "AUDITOR");

        assertEquals("审核员改的", vo.getTitle());
    }
}
