package com.literature.literature_platform.mapper;

import com.literature.literature_platform.entity.Chapter;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ChapterMapper {

    /**
     * 插入章节（🆕 补上 create_time 和 update_time）
     */
    @Insert("INSERT INTO sys_chapter (article_id, chapter_number, chapter_title, content, word_count, sort_order, create_time, update_time) " +
            "VALUES (#{articleId}, #{chapterNumber}, #{chapterTitle}, #{content}, #{wordCount}, #{sortOrder}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Chapter chapter);

    /**
     * 查询某作品的所有章节（按排序号升序）
     */
    @Select("SELECT * FROM sys_chapter WHERE article_id = #{articleId} ORDER BY sort_order ASC, create_time ASC")
    @Results(id = "chapterMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "articleId", column = "article_id"),
            @Result(property = "chapterNumber", column = "chapter_number"),
            @Result(property = "chapterTitle", column = "chapter_title"),
            @Result(property = "content", column = "content"),
            @Result(property = "wordCount", column = "word_count"),
            @Result(property = "viewCount", column = "view_count"),
            @Result(property = "sortOrder", column = "sort_order"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<Chapter> findByArticleId(@Param("articleId") Long articleId);

    /**
     * 根据ID查询章节
     */
    @Select("SELECT * FROM sys_chapter WHERE id = #{id}")
    @ResultMap("chapterMap")
    Chapter findById(@Param("id") Long id);

    /**
     * 查询某作品的最新章节（排序号最大的）
     */
    @Select("SELECT * FROM sys_chapter WHERE article_id = #{articleId} ORDER BY sort_order DESC, create_time DESC LIMIT 1")
    @ResultMap("chapterMap")
    Chapter findLatestByArticleId(@Param("articleId") Long articleId);

    /**
     * 统计某作品的章节总数
     */
    @Select("SELECT COUNT(*) FROM sys_chapter WHERE article_id = #{articleId}")
    int countByArticleId(@Param("articleId") Long articleId);

    /**
     * 更新章节（动态 SQL：只更新非 null 字段，防止字段被覆盖成 null）
     */
    @Update("<script>" +
            "UPDATE sys_chapter " +
            "<set>" +
            "<if test='chapterNumber != null'>chapter_number = #{chapterNumber},</if>" +
            "<if test='chapterTitle != null'>chapter_title = #{chapterTitle},</if>" +
            "<if test='content != null'>content = #{content},</if>" +
            "<if test='wordCount != null'>word_count = #{wordCount},</if>" +
            "<if test='sortOrder != null'>sort_order = #{sortOrder},</if>" +
            "<if test='viewCount != null'>view_count = #{viewCount},</if>" +
            "update_time = NOW()," +
            "</set>" +
            " WHERE id = #{id}" +
            "</script>")
    int update(Chapter chapter);

    /**
     * 删除章节
     */
    @Delete("DELETE FROM sys_chapter WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 更新章节浏览量
     */
    @Update("UPDATE sys_chapter SET view_count = view_count + 1 WHERE id = #{id}")
    int incrementViewCount(@Param("id") Long id);
}