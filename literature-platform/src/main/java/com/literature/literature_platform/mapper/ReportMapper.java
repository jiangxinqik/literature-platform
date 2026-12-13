package com.literature.literature_platform.mapper;

import com.literature.literature_platform.dto.ReportVO;
import com.literature.literature_platform.entity.Report;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 举报 Mapper（注解式，无 XML）
 *
 * <p>驼峰自动映射已开启（application.yaml: {@code map-underscore-to-camel-case=true}），
 * 常规列（article_id → articleId）不写 {@code @Results} 也能映射。
 *
 * <p>此处仍显式写 {@code @Results}，原因是跨表 join 里存在别名与字段名对不上的列
 * （如 {@code a.title AS article_title}），显式写映射更可控，也避免以后改 SQL 时靠猜。
 * <p>注：早期版本这里写的是"不依赖驼峰自动映射"，那是 10.29 排查时的临时结论，已过时。
 */
@Mapper
public interface ReportMapper {

    /**
     * 新增举报单
     */
    @Insert("INSERT INTO sys_report(article_id, reporter_id, reporter_name, reason_type, reason_detail, status) " +
            "VALUES(#{articleId}, #{reporterId}, #{reporterName}, #{reasonType}, #{reasonDetail}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Report report);

    /**
     * 统计某用户对某作品的举报次数（用于防重复举报）
     */
    @Select("SELECT COUNT(*) FROM sys_report WHERE article_id = #{articleId} AND reporter_id = #{reporterId}")
    int countByArticleAndReporter(@Param("articleId") Long articleId, @Param("reporterId") Long reporterId);

    /**
     * 按 ID 查询举报单
     */
    @Select("SELECT id, article_id, reporter_id, reporter_name, reason_type, reason_detail, " +
            "status, handle_remark, handler_id, handler_name, handle_time, create_time " +
            "FROM sys_report WHERE id = #{id}")
    @Results(id = "reportMap", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "article_id", property = "articleId"),
            @Result(column = "reporter_id", property = "reporterId"),
            @Result(column = "reporter_name", property = "reporterName"),
            @Result(column = "reason_type", property = "reasonType"),
            @Result(column = "reason_detail", property = "reasonDetail"),
            @Result(column = "status", property = "status"),
            @Result(column = "handle_remark", property = "handleRemark"),
            @Result(column = "handler_id", property = "handlerId"),
            @Result(column = "handler_name", property = "handlerName"),
            @Result(column = "handle_time", property = "handleTime"),
            @Result(column = "create_time", property = "createTime")
    })
    Report findById(@Param("id") Long id);

    /**
     * 管理端分页查询举报列表（关联作品标题与当前状态）
     *
     * <p>keyword 已在 Service 层做过空串转 null 处理，这里只判 null。</p>
     */
    @Select("<script>" +
            "SELECT r.id, r.article_id, a.title AS article_title, a.status AS article_status, " +
            "r.reporter_id, r.reporter_name, r.reason_type, r.reason_detail, r.status, " +
            "r.handle_remark, r.handler_name, r.handle_time, r.create_time " +
            "FROM sys_report r LEFT JOIN sys_article a ON r.article_id = a.id " +
            "<where>" +
            "<if test='status != null'> r.status = #{status} </if>" +
            "<if test='keyword != null'> AND (a.title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR r.reporter_name LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "</where>" +
            " ORDER BY r.status ASC, r.create_time DESC" +
            " LIMIT #{offset}, #{pageSize}" +
            "</script>")
    @Results(id = "reportVOMap", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "article_id", property = "articleId"),
            @Result(column = "article_title", property = "articleTitle"),
            @Result(column = "article_status", property = "articleStatus"),
            @Result(column = "reporter_id", property = "reporterId"),
            @Result(column = "reporter_name", property = "reporterName"),
            @Result(column = "reason_type", property = "reasonType"),
            @Result(column = "reason_detail", property = "reasonDetail"),
            @Result(column = "status", property = "status"),
            @Result(column = "handle_remark", property = "handleRemark"),
            @Result(column = "handler_name", property = "handlerName"),
            @Result(column = "handle_time", property = "handleTime"),
            @Result(column = "create_time", property = "createTime")
    })
    List<ReportVO> findAdminList(@Param("status") Integer status,
                                 @Param("keyword") String keyword,
                                 @Param("offset") Integer offset,
                                 @Param("pageSize") Integer pageSize);

    /**
     * 管理端举报列表总数
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_report r LEFT JOIN sys_article a ON r.article_id = a.id " +
            "<where>" +
            "<if test='status != null'> r.status = #{status} </if>" +
            "<if test='keyword != null'> AND (a.title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR r.reporter_name LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "</where>" +
            "</script>")
    int countAdminList(@Param("status") Integer status, @Param("keyword") String keyword);

    /**
     * 处理举报单（只允许从「待处理」流转，避免重复处理覆盖结果）
     */
    @Update("UPDATE sys_report SET status = #{status}, handle_remark = #{handleRemark}, " +
            "handler_id = #{handlerId}, handler_name = #{handlerName}, handle_time = #{handleTime} " +
            "WHERE id = #{id} AND status = 0")
    int updateHandle(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("handleRemark") String handleRemark,
                     @Param("handlerId") Long handlerId,
                     @Param("handlerName") String handlerName,
                     @Param("handleTime") LocalDateTime handleTime);

    /**
     * 待处理举报总数（后台角标用）
     */
    @Select("SELECT COUNT(*) FROM sys_report WHERE status = 0")
    int countPending();
}
