package com.literature.literature_platform.mapper;

import com.literature.literature_platform.entity.Collect;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CollectMapper {

    /**
     * 添加收藏记录
     */
    @Insert("INSERT INTO sys_collect(user_id, article_id) VALUES(#{userId}, #{articleId})")
    int insert(Collect collect);

    /**
     * 取消收藏
     */
    @Delete("DELETE FROM sys_collect WHERE user_id = #{userId} AND article_id = #{articleId}")
    int delete(@Param("userId") Long userId, @Param("articleId") Long articleId);

    /**
     * 查询用户是否已收藏
     */
    @Select("SELECT COUNT(*) FROM sys_collect WHERE user_id = #{userId} AND article_id = #{articleId}")
    int countByUserAndArticle(@Param("userId") Long userId, @Param("articleId") Long articleId);

    /**
     * 获取作品收藏数
     */
    @Select("SELECT COUNT(*) FROM sys_collect WHERE article_id = #{articleId}")
    int countByArticleId(@Param("articleId") Long articleId);

    /**
     * 获取用户收藏的作品ID列表（不分页，供推荐等场景）
     */
    @Select("SELECT article_id FROM sys_collect WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Long> findArticleIdsByUserId(@Param("userId") Long userId);

    /**
     * 分页获取用户收藏的作品ID列表
     */
    @Select("SELECT article_id FROM sys_collect WHERE user_id = #{userId} ORDER BY create_time DESC LIMIT #{offset}, #{pageSize}")
    List<Long> findArticleIdsByUserIdPage(@Param("userId") Long userId,
                                          @Param("offset") int offset,
                                          @Param("pageSize") int pageSize);

    /**
     * 获取用户收藏数量
     */
    @Select("SELECT COUNT(*) FROM sys_collect WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") Long userId);


    /**
     * 获取用户收藏最多的分类（取前3个）
     */
    @Select("SELECT a.category FROM sys_collect c " +
            "LEFT JOIN sys_article a ON c.article_id = a.id " +
            "WHERE c.user_id = #{userId} AND a.deleted = 0 AND a.category IS NOT NULL " +
            "GROUP BY a.category ORDER BY COUNT(*) DESC LIMIT 3")
    List<String> getFavoriteCategoriesByUser(@Param("userId") Long userId);
}