package com.literature.literature_platform.mapper;

import com.literature.literature_platform.entity.Like;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface LikeMapper {

    /**
     * 添加点赞记录
     */
    @Insert("INSERT INTO sys_like(user_id, article_id) VALUES(#{userId}, #{articleId})")
    int insert(Like like);

    /**
     * 取消点赞
     */
    @Delete("DELETE FROM sys_like WHERE user_id = #{userId} AND article_id = #{articleId}")
    int delete(@Param("userId") Long userId, @Param("articleId") Long articleId);

    /**
     * 查询用户是否已点赞
     */
    @Select("SELECT COUNT(*) FROM sys_like WHERE user_id = #{userId} AND article_id = #{articleId}")
    int countByUserAndArticle(@Param("userId") Long userId, @Param("articleId") Long articleId);

    /**
     * 获取作品点赞数
     */
    @Select("SELECT COUNT(*) FROM sys_like WHERE article_id = #{articleId}")
    int countByArticleId(@Param("articleId") Long articleId);


    /**
     * 获取用户点赞最多的分类（取前3个）
     */
    @Select("SELECT a.category FROM sys_like l " +
            "LEFT JOIN sys_article a ON l.article_id = a.id " +
            "WHERE l.user_id = #{userId} AND a.deleted = 0 AND a.category IS NOT NULL " +
            "GROUP BY a.category ORDER BY COUNT(*) DESC LIMIT 3")
    List<String> getFavoriteCategoriesByUser(@Param("userId") Long userId);

    /**
     * 用户点赞过的作品 ID，用于推荐时排除已看过的内容
     */
    @Select("SELECT article_id FROM sys_like WHERE user_id = #{userId}")
    List<Long> findArticleIdsByUserId(@Param("userId") Long userId);
}