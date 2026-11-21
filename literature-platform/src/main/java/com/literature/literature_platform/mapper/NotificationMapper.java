package com.literature.literature_platform.mapper;

import com.literature.literature_platform.entity.Notification;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface NotificationMapper {

    @Insert("INSERT INTO sys_notification (user_id, type, title, content, source_id, source_user_id, source_user_name) " +
            "VALUES (#{userId}, #{type}, #{title}, #{content}, #{sourceId}, #{sourceUserId}, #{sourceUserName})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Notification notification);

    @Select("SELECT * FROM sys_notification WHERE user_id = #{userId} ORDER BY create_time DESC")
    @Results(id = "notificationMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "type", column = "type"),
            @Result(property = "title", column = "title"),
            @Result(property = "content", column = "content"),
            @Result(property = "sourceId", column = "source_id"),
            @Result(property = "sourceUserId", column = "source_user_id"),
            @Result(property = "sourceUserName", column = "source_user_name"),
            @Result(property = "isRead", column = "is_read"),
            @Result(property = "createTime", column = "create_time")
    })
    List<Notification> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM sys_notification WHERE user_id = #{userId} ORDER BY create_time DESC LIMIT #{offset}, #{pageSize}")
    @ResultMap("notificationMap")
    List<Notification> findByPage(@Param("userId") Long userId,
                                  @Param("offset") int offset,
                                  @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM sys_notification WHERE user_id = #{userId} AND is_read = 0")
    int countUnread(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM sys_notification WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") Long userId);

    @Update("UPDATE sys_notification SET is_read = 1 WHERE id = #{id} AND user_id = #{userId}")
    int markAsRead(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE sys_notification SET is_read = 1 WHERE user_id = #{userId} AND is_read = 0")
    int markAllAsRead(@Param("userId") Long userId);

    @Delete("DELETE FROM sys_notification WHERE id = #{id} AND user_id = #{userId}")
    int deleteById(@Param("id") Long id, @Param("userId") Long userId);
}