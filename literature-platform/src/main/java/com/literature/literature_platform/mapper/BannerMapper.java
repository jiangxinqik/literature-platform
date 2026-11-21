package com.literature.literature_platform.mapper;

import com.literature.literature_platform.entity.Banner;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BannerMapper {

    @Select("SELECT * FROM sys_banner ORDER BY sort_order ASC, id DESC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "imageUrl", column = "image_url"),
            @Result(property = "linkUrl", column = "link_url"),
            @Result(property = "linkType", column = "link_type"),
            @Result(property = "linkId", column = "link_id"),
            @Result(property = "sortOrder", column = "sort_order"),
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<Banner> selectAll();

    @Select("SELECT * FROM sys_banner WHERE status = 1 ORDER BY sort_order ASC, id DESC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "imageUrl", column = "image_url"),
            @Result(property = "linkUrl", column = "link_url"),
            @Result(property = "linkType", column = "link_type"),
            @Result(property = "linkId", column = "link_id"),
            @Result(property = "sortOrder", column = "sort_order"),
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<Banner> selectEnabled();

    @Select("SELECT * FROM sys_banner WHERE id = #{id}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "imageUrl", column = "image_url"),
            @Result(property = "linkUrl", column = "link_url"),
            @Result(property = "linkType", column = "link_type"),
            @Result(property = "linkId", column = "link_id"),
            @Result(property = "sortOrder", column = "sort_order"),
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    Banner selectById(@Param("id") Long id);

    @Insert("INSERT INTO sys_banner (title, image_url, link_url, link_type, link_id, sort_order, status) " +
            "VALUES (#{title}, #{imageUrl}, #{linkUrl}, #{linkType}, #{linkId}, #{sortOrder}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Banner banner);

    @Update("UPDATE sys_banner SET title = #{title}, image_url = #{imageUrl}, link_url = #{linkUrl}, " +
            "link_type = #{linkType}, link_id = #{linkId}, sort_order = #{sortOrder}, status = #{status} " +
            "WHERE id = #{id}")
    int update(Banner banner);

    @Delete("DELETE FROM sys_banner WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Update("UPDATE sys_banner SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}