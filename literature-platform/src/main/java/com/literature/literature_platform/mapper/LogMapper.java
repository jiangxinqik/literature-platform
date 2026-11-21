package com.literature.literature_platform.mapper;

import com.literature.literature_platform.entity.Log;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface LogMapper {

    /**
     * 插入日志（🆕 补充 create_time = NOW()）
     */
    @Insert("INSERT INTO sys_log (user_id, username, operation, method, params, ip, user_agent, status, error_msg, cost_time, create_time) " +
            "VALUES (#{userId}, #{username}, #{operation}, #{method}, #{params}, #{ip}, #{userAgent}, #{status}, #{errorMsg}, #{costTime}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Log log);

    /**
     * 查询所有日志（按时间倒序）
     */
    @Select("SELECT * FROM sys_log ORDER BY create_time DESC")
    @Results(id = "logMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "username", column = "username"),
            @Result(property = "operation", column = "operation"),
            @Result(property = "method", column = "method"),
            @Result(property = "params", column = "params"),
            @Result(property = "ip", column = "ip"),
            @Result(property = "userAgent", column = "user_agent"),
            @Result(property = "status", column = "status"),
            @Result(property = "errorMsg", column = "error_msg"),
            @Result(property = "costTime", column = "cost_time"),
            @Result(property = "createTime", column = "create_time")
    })
    List<Log> selectAll();

    /**
     * 分页查询日志（支持筛选）
     */
    @Select("<script>" +
            "SELECT * FROM sys_log WHERE 1=1 " +
            "<if test='username != null and username != \"\"'>AND username LIKE CONCAT('%', #{username}, '%')</if>" +
            "<if test='operation != null and operation != \"\"'>AND operation = #{operation}</if>" +
            "<if test='status != null'>AND status = #{status}</if>" +
            "<if test='startTime != null and startTime != \"\"'>AND create_time &gt;= #{startTime}</if>" +
            "<if test='endTime != null and endTime != \"\"'>AND create_time &lt;= #{endTime}</if>" +
            "ORDER BY create_time DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    @ResultMap("logMap")
    List<Log> findByPage(@Param("offset") int offset,
                         @Param("pageSize") int pageSize,
                         @Param("username") String username,
                         @Param("operation") String operation,
                         @Param("status") Integer status,
                         @Param("startTime") String startTime,
                         @Param("endTime") String endTime);

    /**
     * 按条件查询全部日志（不分页，导出用）
     */
    @Select("<script>" +
            "SELECT * FROM sys_log WHERE 1=1 " +
            "<if test='username != null and username != \"\"'>AND username LIKE CONCAT('%', #{username}, '%')</if>" +
            "<if test='operation != null and operation != \"\"'>AND operation = #{operation}</if>" +
            "<if test='status != null'>AND status = #{status}</if>" +
            "<if test='startTime != null and startTime != \"\"'>AND create_time &gt;= #{startTime}</if>" +
            "<if test='endTime != null and endTime != \"\"'>AND create_time &lt;= #{endTime}</if>" +
            "ORDER BY create_time DESC" +
            "</script>")
    @ResultMap("logMap")
    List<Log> findByFilter(@Param("username") String username,
                           @Param("operation") String operation,
                           @Param("status") Integer status,
                           @Param("startTime") String startTime,
                           @Param("endTime") String endTime);

    /**
     * 统计日志数量（支持筛选）
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_log WHERE 1=1 " +
            "<if test='username != null and username != \"\"'>AND username LIKE CONCAT('%', #{username}, '%')</if>" +
            "<if test='operation != null and operation != \"\"'>AND operation = #{operation}</if>" +
            "<if test='status != null'>AND status = #{status}</if>" +
            "<if test='startTime != null and startTime != \"\"'>AND create_time &gt;= #{startTime}</if>" +
            "<if test='endTime != null and endTime != \"\"'>AND create_time &lt;= #{endTime}</if>" +
            "</script>")
    long countByFilter(@Param("username") String username,
                       @Param("operation") String operation,
                       @Param("status") Integer status,
                       @Param("startTime") String startTime,
                       @Param("endTime") String endTime);

    /**
     * 根据ID查询日志
     */
    @Select("SELECT * FROM sys_log WHERE id = #{id}")
    @ResultMap("logMap")
    Log selectById(@Param("id") Long id);

    /**
     * 删除日志
     */
    @Delete("DELETE FROM sys_log WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 清空日志
     */
    @Delete("DELETE FROM sys_log")
    int deleteAll();
}