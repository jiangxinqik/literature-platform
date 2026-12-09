package com.literature.literature_platform.mapper;

import com.literature.literature_platform.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.time.LocalDate;

@Mapper
public interface UserMapper {

    /**
     * 根据用户名查询用户（只查未删除的，逻辑删除的账号不能再登录）
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    User selectByUsername(@Param("username") String username);

    /**
     * 检查用户名是否存在
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE username = #{username}")
    int countByUsername(@Param("username") String username);

    /**
     * 检查邮箱是否存在
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE email = #{email}")
    int countByEmail(@Param("email") String email);

    /**
     * 插入新用户
     */
    @Insert("INSERT INTO sys_user(username, password, nickname, email, role, status) " +
            "VALUES(#{username}, #{password}, #{nickname}, #{email}, #{role}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    /**
     * 根据ID查询用户（只查未删除的，逻辑删除的账号视为不存在）
     */
    @Select("SELECT * FROM sys_user WHERE id = #{id} AND deleted = 0")
    User selectById(@Param("id") Long id);

    /**
     * 更新用户信息（昵称、邮箱）- 使用独立参数
     */
    @Update("UPDATE sys_user SET nickname = #{nickname}, email = #{email} WHERE id = #{id}")
    int updateById(@Param("id") Long id, @Param("nickname") String nickname, @Param("email") String email);

    /**
     * 更新密码
     */
    @Update("UPDATE sys_user SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 更新用户头像
     */
    @Update("UPDATE sys_user SET avatar = #{avatar} WHERE id = #{id}")
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);
    /**
     * 根据ID查询用户（只查未删除的，逻辑删除的账号视为不存在）
     */
    @Select("SELECT * FROM sys_user WHERE id = #{id} AND deleted = 0")
    User findById(@Param("id") Long id);

    /**
     * 查询所有用户（未删除）
     */
    @Select("SELECT * FROM sys_user WHERE deleted = 0 ORDER BY id DESC")
    List<User> findAll();

    /**
     * 更新用户状态
     */
    @Update("UPDATE sys_user SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 更新用户角色（读者申请成为作者、管理员改角色）
     */
    @Update("UPDATE sys_user SET role = #{role} WHERE id = #{id}")
    int updateRole(@Param("id") Long id, @Param("role") String role);

    /**
     * 删除用户（逻辑删除：只打标记，行保留，便于追溯）
     * <p>⚠️ 注意：sys_user 的 username / email 有唯一索引，逻辑删除后这两列仍被占用，
     * 所以同名/同邮箱不能再次注册。要让名字可复用，得把唯一索引改成 (username, deleted) 复合索引，
     * 当前按"已注销账号保留唯一性"来处理。
     */
    @Update("UPDATE sys_user SET deleted = 1 WHERE id = #{id} AND deleted = 0")
    int deleteById(@Param("id") Long id);


    /**
     * 分页查询用户（支持筛选）
     */
    @Select("<script>" +
            "SELECT * FROM sys_user WHERE deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (username LIKE CONCAT('%', #{keyword}, '%') OR nickname LIKE CONCAT('%', #{keyword}, '%') OR email LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='role != null and role != \"\"'>AND role = #{role}</if>" +
            "<if test='status != null'>AND status = #{status}</if>" +
            "ORDER BY id DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<User> findByPage(@Param("offset") int offset,
                          @Param("pageSize") int pageSize,
                          @Param("keyword") String keyword,
                          @Param("role") String role,
                          @Param("status") Integer status);

    /**
     * 统计用户数量（支持筛选）
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_user WHERE deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (username LIKE CONCAT('%', #{keyword}, '%') OR nickname LIKE CONCAT('%', #{keyword}, '%') OR email LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='role != null and role != \"\"'>AND role = #{role}</if>" +
            "<if test='status != null'>AND status = #{status}</if>" +
            "</script>")
    long countByFilter(@Param("keyword") String keyword,
                       @Param("role") String role,
                       @Param("status") Integer status);


    /**
     * 统计总用户数（未删除）
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE deleted = 0")
    Long countAll();

    /**
     * 统计某天注册的用户数
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE DATE(create_time) = #{date} AND deleted = 0")
    Long countByDate(@Param("date") LocalDate date);
}