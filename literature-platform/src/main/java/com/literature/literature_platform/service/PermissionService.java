package com.literature.literature_platform.service;

import com.literature.literature_platform.entity.Permission;
import java.util.List;
import java.util.Set;

public interface PermissionService {

    /**
     * 根据角色编码获取权限标识集合
     */
    Set<String> getPermissionsByRole(String roleCode);

    /**
     * 获取角色所有权限
     */
    List<Permission> getPermissionListByRole(String roleCode);

    /**
     * 检查是否有指定权限
     */
    boolean hasPermission(String roleCode, String permissionCode);

    /**
     * 查询全部启用中的权限（供权限分配页面使用）
     */
    List<Permission> getAllPermissions();

    /**
     * 查询某角色已分配的权限 ID 列表
     */
    List<Long> getPermissionIdsByRole(String roleCode);

    /**
     * 保存某角色的权限分配（整体覆盖）
     *
     * @param roleCode      角色编码
     * @param permissionIds 该角色最终拥有的权限 ID，传空集合表示收回全部权限
     * @return 实际写入的权限条数
     */
    int saveRolePermissions(String roleCode, List<Long> permissionIds);
}