package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.entity.Permission;
import com.literature.literature_platform.enums.RoleEnum;
import com.literature.literature_platform.mapper.PermissionMapper;
import com.literature.literature_platform.service.PermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PermissionServiceImpl implements PermissionService {

    private final PermissionMapper permissionMapper;

    public PermissionServiceImpl(PermissionMapper permissionMapper) {
        this.permissionMapper = permissionMapper;
    }

    @Override
    public Set<String> getPermissionsByRole(String roleCode) {
        List<Permission> permissions = permissionMapper.findPermissionsByRoleCode(roleCode);
        return permissions.stream()
                .map(Permission::getPermissionCode)
                .collect(Collectors.toSet());
    }

    @Override
    public List<Permission> getPermissionListByRole(String roleCode) {
        return permissionMapper.findPermissionsByRoleCode(roleCode);
    }

    @Override
    public boolean hasPermission(String roleCode, String permissionCode) {
        Set<String> permissions = getPermissionsByRole(roleCode);
        return permissions.contains(permissionCode);
    }

    @Override
    public List<Permission> getAllPermissions() {
        return permissionMapper.findAll();
    }

    @Override
    public List<Long> getPermissionIdsByRole(String roleCode) {
        if (roleCode == null || roleCode.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return permissionMapper.findPermissionIdsByRole(roleCode.trim().toUpperCase());
    }

    /**
     * 保存角色权限分配。
     *
     * <p>采用「整体覆盖」策略：先按角色清空，再逐条写入。前端只需提交最终勾选
     * 结果，不必计算增删差异，逻辑简单也不会残留孤儿记录。</p>
     *
     * <p>两处防护：</p>
     * <ol>
     *   <li>只接受 sys_permission 中真实存在且启用中的权限 ID，防止前端伪造脏 ID；</li>
     *   <li>管理员角色强制保留 role:manage —— 一旦管理员把这条勾掉，
     *       自己就再也打不开权限分配页面，系统将无法恢复。</li>
     * </ol>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int saveRolePermissions(String roleCode, List<Long> permissionIds) {
        if (roleCode == null || roleCode.trim().isEmpty()) {
            throw new IllegalArgumentException("角色编码不能为空");
        }
        String code = roleCode.trim().toUpperCase();

        boolean roleExists = false;
        for (RoleEnum role : RoleEnum.values()) {
            if (role.name().equals(code)) {
                roleExists = true;
                break;
            }
        }
        if (!roleExists) {
            throw new IllegalArgumentException("角色不存在：" + roleCode);
        }

        Set<Long> validIds = permissionMapper.findAll().stream()
                .map(Permission::getId)
                .collect(Collectors.toSet());

        List<Long> target = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        if (permissionIds != null) {
            for (Long pid : permissionIds) {
                if (pid != null && validIds.contains(pid) && seen.add(pid)) {
                    target.add(pid);
                }
            }
        }

        if (RoleEnum.ADMIN.name().equals(code)) {
            Permission roleManage = permissionMapper.findByCode("role:manage");
            if (roleManage != null && !target.contains(roleManage.getId())) {
                target.add(roleManage.getId());
            }
        }

        permissionMapper.deleteByRoleCode(code);
        for (Long pid : target) {
            permissionMapper.insertRolePermission(code, pid);
        }
        return target.size();
    }
}
