package com.literature.literature_platform.mapper;

import com.literature.literature_platform.entity.Comment;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CommentMapper {

    /**
     * 插入评论
     */
    @Insert("INSERT INTO sys_comment (article_id, user_id, parent_id, reply_to_user_id, content) " +
            "VALUES (#{articleId}, #{userId}, #{parentId}, #{replyToUserId}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Comment comment);

    /**
     * 查询某作品的所有评论（一次性查全，含顶级 + 所有子评论）
     */
    @Select("SELECT c.id, c.article_id, c.user_id, c.parent_id, c.reply_to_user_id, c.content, c.like_count, c.status, c.create_time, c.update_time, " +
            "u.username, u.nickname, " +
            "ru.username as replyToUsername, ru.nickname as replyToNickname " +
            "FROM sys_comment c " +
            "LEFT JOIN sys_user u ON c.user_id = u.id " +
            "LEFT JOIN sys_user ru ON c.reply_to_user_id = ru.id " +
            "WHERE c.article_id = #{articleId} AND c.status = 1 " +
            "ORDER BY c.create_time ASC")
    @Results(id = "commentMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "articleId", column = "article_id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "parentId", column = "parent_id"),
            @Result(property = "replyToUserId", column = "reply_to_user_id"),
            @Result(property = "content", column = "content"),
            @Result(property = "likeCount", column = "like_count"),
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time"),
            @Result(property = "username", column = "username"),
            @Result(property = "nickname", column = "nickname"),
            @Result(property = "replyToUsername", column = "replyToUsername"),
            @Result(property = "replyToNickname", column = "replyToNickname")
    })
    List<Comment> selectAllByArticleId(@Param("articleId") Long articleId);

    /**
     * 🆕 分页查询顶级评论（parent_id = 0）
     */
    @Select("SELECT c.id, c.article_id, c.user_id, c.parent_id, c.reply_to_user_id, c.content, c.like_count, c.status, c.create_time, c.update_time, " +
            "u.username, u.nickname, " +
            "ru.username as replyToUsername, ru.nickname as replyToNickname " +
            "FROM sys_comment c " +
            "LEFT JOIN sys_user u ON c.user_id = u.id " +
            "LEFT JOIN sys_user ru ON c.reply_to_user_id = ru.id " +
            "WHERE c.article_id = #{articleId} AND c.parent_id = 0 AND c.status = 1 " +
            "ORDER BY c.create_time DESC " +
            "LIMIT #{offset}, #{pageSize}")
    @ResultMap("commentMap")
    List<Comment> selectTopLevelByPage(@Param("articleId") Long articleId,
                                       @Param("offset") int offset,
                                       @Param("pageSize") int pageSize);

    /**
     * 🆕 统计顶级评论数
     */
    @Select("SELECT COUNT(*) FROM sys_comment WHERE article_id = #{articleId} AND parent_id = 0 AND status = 1")
    int countTopLevel(@Param("articleId") Long articleId);

    /**
     * 根据ID查询评论
     */
    @Select("SELECT c.id, c.article_id, c.user_id, c.parent_id, c.reply_to_user_id, c.content, c.like_count, c.status, c.create_time, c.update_time, " +
            "u.username, u.nickname, " +
            "ru.username as replyToUsername, ru.nickname as replyToNickname " +
            "FROM sys_comment c " +
            "LEFT JOIN sys_user u ON c.user_id = u.id " +
            "LEFT JOIN sys_user ru ON c.reply_to_user_id = ru.id " +
            "WHERE c.id = #{commentId}")
    @ResultMap("commentMap")
    Comment selectById(@Param("commentId") Long commentId);

    /**
     * 删除评论（逻辑删除）
     */
    @Update("UPDATE sys_comment SET status = 0 WHERE id = #{commentId}")
    int deleteById(@Param("commentId") Long commentId);

    /**
     * 统计某作品的评论总数
     */
    @Select("SELECT COUNT(*) FROM sys_comment WHERE article_id = #{articleId} AND status = 1")
    int countByArticleId(@Param("articleId") Long articleId);

    /**
     * 查询某用户是否已评论某作品
     */
    @Select("SELECT COUNT(*) FROM sys_comment WHERE article_id = #{articleId} AND user_id = #{userId} AND status = 1")
    int countUserComment(@Param("articleId") Long articleId, @Param("userId") Long userId);

    /**
     * 统计总评论数（未删除的）
     */
    @Select("SELECT COUNT(*) FROM sys_comment WHERE status = 1")
    Long countAll();

    /**
     * 用户评论过的作品 ID，用于推荐时排除已看过的内容
     */
    @Select("SELECT DISTINCT article_id FROM sys_comment WHERE user_id = #{userId} AND status = 1")
    List<Long> findArticleIdsByUserId(@Param("userId") Long userId);
}