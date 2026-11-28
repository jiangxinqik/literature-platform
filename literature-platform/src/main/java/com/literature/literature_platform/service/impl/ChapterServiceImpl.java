package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.exception.BusinessException;
import com.literature.literature_platform.entity.Chapter;
import com.literature.literature_platform.mapper.ArticleMapper;
import com.literature.literature_platform.mapper.ChapterMapper;
import com.literature.literature_platform.service.ChapterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ChapterServiceImpl implements ChapterService {

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Override
    @Transactional
    public Chapter addChapter(Chapter chapter) {
        // 计算字数
        if (chapter.getContent() != null) {
            chapter.setWordCount(calculateWordCount(chapter.getContent()));
        }
        // 默认排序号
        if (chapter.getSortOrder() == null) {
            chapter.setSortOrder(0);
        }
        chapterMapper.insert(chapter);

        // 🆕 更新作品的最近更新时间 + 重新统计总字数
        if (chapter.getArticleId() != null) {
            refreshArticleWordCount(chapter.getArticleId());
            articleMapper.updateUpdateTime(chapter.getArticleId()); // 强制兜底更新
        }

        return chapter;
    }

    @Override
    public List<Chapter> getChaptersByArticleId(Long articleId) {
        return chapterMapper.findByArticleId(articleId);
    }

    @Override
    public Chapter getChapterById(Long id) {
        return chapterMapper.findById(id);
    }

    @Override
    public Chapter getLatestChapter(Long articleId) {
        return chapterMapper.findLatestByArticleId(articleId);
    }

    @Override
    public int countChapters(Long articleId) {
        return chapterMapper.countByArticleId(articleId);
    }

    @Override
    @Transactional
    public Chapter updateChapter(Chapter chapter) {
        // 🆕 关键：先查原章节
        Chapter origin = chapterMapper.findById(chapter.getId());
        if (origin == null) {
            throw new BusinessException(404, "章节不存在");
        }

        // 🆕 用原值兜底，防止前端没传字段导致 null 覆盖
        if (chapter.getArticleId() == null) {
            chapter.setArticleId(origin.getArticleId());
        }
        if (chapter.getChapterNumber() == null) {
            chapter.setChapterNumber(origin.getChapterNumber());
        }
        if (chapter.getChapterTitle() == null) {
            chapter.setChapterTitle(origin.getChapterTitle());
        }
        if (chapter.getSortOrder() == null) {
            chapter.setSortOrder(origin.getSortOrder());
        }

        // 重新计算字数
        if (chapter.getContent() != null) {
            chapter.setWordCount(calculateWordCount(chapter.getContent()));
        } else {
            chapter.setWordCount(origin.getWordCount());
        }

        chapterMapper.update(chapter);

        // 🆕 更新作品的最近更新时间 + 重新统计总字数
        if (chapter.getArticleId() != null) {
            refreshArticleWordCount(chapter.getArticleId());
            articleMapper.updateUpdateTime(chapter.getArticleId()); // 强制兜底更新
        }

        return chapter;
    }

    @Override
    @Transactional
    public boolean deleteChapter(Long id) {
        // 先查出章节，获取所属作品ID
        Chapter chapter = chapterMapper.findById(id);
        if (chapter == null) {
            return false;
        }

        boolean result = chapterMapper.deleteById(id) > 0;

        // 🆕 更新作品的最近更新时间 + 重新统计总字数
        if (result && chapter.getArticleId() != null) {
            refreshArticleWordCount(chapter.getArticleId());
            articleMapper.updateUpdateTime(chapter.getArticleId()); // 强制兜底更新
        }

        return result;
    }

    /**
     * 🆕 重新统计作品的总字数（累加所有章节字数）并更新
     */
    private void refreshArticleWordCount(Long articleId) {
        List<Chapter> chapters = chapterMapper.findByArticleId(articleId);
        int total = 0;
        for (Chapter c : chapters) {
            if (c.getWordCount() != null) {
                total += c.getWordCount();
            }
        }
        articleMapper.updateWordCount(articleId, total);
    }

    /**
     * 🆕 字数统计精修版（汉字、英文单词、数字算 1 字，标点空格不算）
     */
    private int calculateWordCount(String content) {
        if (content == null) return 0;
        // 去除 HTML 标签
        String plainText = content.replaceAll("<[^>]+>", "");
        // 汉字、英文字母、数字算 1 个字
        int count = 0;
        Pattern pattern = Pattern.compile("[\\u4e00-\\u9fa5]|[a-zA-Z]+|[0-9]+");
        Matcher matcher = pattern.matcher(plainText);
        while (matcher.find()) {
            count++;
        }
        return count;
    }
}