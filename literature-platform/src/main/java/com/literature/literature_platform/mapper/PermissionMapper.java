package com.literature.literature_platform.mapper;

import com.literature.literature_platform.entity.Permission;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PermissionMapper {

    /**
     * 根据角色编码查询权限列表
     */
    @Select("SELECT p.id, p.permission_name, p.permission_code, p.parent_id, p.type, p.sort_order, p.status, p.create_time, p.update_time " +
            "FROM sys_permission p " +
            "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "WHERE rp.role_code = #{roleCode} AND p.status = 1 " +
            "ORDER BY p.sort_order ASC")
    @Results(id = "permissionResultMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "permissionName", column = "permission_name"),
            @Result(property = "permissionCode", column = "permission_code"),
            @Result(property = "parentId", column = "parent_id"),
            @Result(property = "type", column = "type"),
            @Result(property = "sortOrder", column = "sort_order"),
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<Permission> findPermissionsByRoleCode(@Param("roleCode") String roleCode);

    /**
     * 查询所有权限
     */
    @Select("SELECT * FROM sys_permission WHERE status = 1 ORDER BY sort_order ASC, id ASC")
    @ResultMap("permissionResultMap")
    List<Permission> findAll();

    /**
     * 根据权限编码查询权限
     */
    @Select("SELECT * FROM sys_permission WHERE permission_code = #{permissionCode}")
    @ResultMap("permissionResultMap")
    Permission findByCode(@Param("permissionCode") String permissionCode);

    /**
     * 查询某角色已分配的权限 ID 集合
     */
    @Select("SELECT p.id FROM sys_permission p " +
            "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "WHERE rp.role_code = #{roleCode} AND p.status = 1 " +
            "ORDER BY p.id ASC")
    List<Long> findPermissionIdsByRole(@Param("roleCode") String roleCode);

    /**
     * 清空某角色的全部权限分配（保存前先删后插）
     */
    @Delete("DELETE FROM sys_role_permission WHERE role_code = #{roleCode}")
    int deleteByRoleCode(@Param("roleCode") String roleCode);

    /**
     * 给角色分配一条权限
     */
    @Insert("INSERT INTO sys_role_permission (role_code, permission_id, create_time) " +
            "VALUES (#{roleCode}, #{permissionId}, NOW())")
    int insertRolePermission(@Param("roleCode") String roleCode,
                             @Param("permissionId") Long permissionId);
}