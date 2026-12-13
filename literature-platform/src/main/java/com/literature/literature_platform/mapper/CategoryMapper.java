package com.literature.literature_platform.mapper;

import com.literature.literature_platform.entity.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {

    /**
     * 查询所有分类（按排序号升序）
     */
    @Select("SELECT * FROM sys_category ORDER BY sort_order ASC, id ASC")
    @Results(id = "categoryMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "description", column = "description"),
            @Result(property = "sortOrder", column = "sort_order"), // 🆕 关键映射
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")//前面java后面数据库,名字同步起来
    })
    List<Category> selectAll();

    /**
     * 查询所有启用的分类
     */
    @Select("SELECT * FROM sys_category WHERE status = 1 ORDER BY sort_order ASC, id ASC")
    @ResultMap("categoryMap")
    List<Category> selectEnabled();

    /**
     * 根据ID查询分类
     */
    @Select("SELECT * FROM sys_category WHERE id = #{id}")
    @ResultMap("categoryMap")
    Category selectById(@Param("id") Long id);

    /**
     * 根据名称查询分类
     */
    @Select("SELECT * FROM sys_category WHERE name = #{name}")
    @ResultMap("categoryMap")
    Category selectByName(@Param("name") String name);

    /**
     * 新增分类
     */
    @Insert("INSERT INTO sys_category (name, description, sort_order, status, create_time) " +
            "VALUES (#{name}, #{description}, #{sortOrder}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Category category);

    /**
     * 更新分类
     */
    @Update("UPDATE sys_category SET name = #{name}, description = #{description}, " +
            "sort_order = #{sortOrder}, status = #{status}, update_time = NOW() " +
            "WHERE id = #{id}")
    int update(Category category);

    /**
     * 删除分类
     */
    @Delete("DELETE FROM sys_category WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 检查分类下是否有作品
     */
    @Select("SELECT COUNT(*) FROM sys_article WHERE category = #{categoryName} AND deleted = 0")
    int countArticlesByCategory(@Param("categoryName") String categoryName);

    /**
     * 分页查询分类
     */
    @Select("SELECT * FROM sys_category ORDER BY sort_order ASC, id ASC LIMIT #{offset}, #{pageSize}")
    @ResultMap("categoryMap")
    List<Category> selectByPage(@Param("offset") int offset, @Param("pageSize") int pageSize);

    /**
     * 查询分类总数
     */
    @Select("SELECT COUNT(*) FROM sys_category")
    int countAll();
}