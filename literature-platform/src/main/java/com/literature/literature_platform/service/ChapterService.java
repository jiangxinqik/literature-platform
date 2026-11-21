package com.literature.literature_platform.service;

import com.literature.literature_platform.entity.Chapter;

import java.util.List;

public interface ChapterService {

    /**
     * 发布章节
     */
    Chapter addChapter(Chapter chapter);

    /**
     * 获取某作品的所有章节
     */
    List<Chapter> getChaptersByArticleId(Long articleId);

    /**
     * 根据ID获取章节
     */
    Chapter getChapterById(Long id);

    /**
     * 获取某作品的最新章节
     */
    Chapter getLatestChapter(Long articleId);

    /**
     * 统计某作品的章节总数
     */
    int countChapters(Long articleId);

    /**
     * 更新章节
     */
    Chapter updateChapter(Chapter chapter);

    /**
     * 删除章节
     */
    boolean deleteChapter(Long id);
}