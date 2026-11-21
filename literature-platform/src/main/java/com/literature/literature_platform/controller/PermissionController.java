package com.literature.literature_platform.controller;

import com.literature.literature_platform.dto.RolePermissionSaveDTO;
import com.literature.literature_platform.dto.RolePermissionVO;
import com.literature.literature_platform.entity.Permission;
import com.literature.literature_platform.enums.RoleEnum;
import com.literature.literature_platform.service.PermissionService;
import com.literature.literature_platform.util.LogAnnotation;
import com.literature.literature_platform.util.Result;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 角色权限管理
 *
 * <p>鉴权分两层：类级别的 hasAnyRole 只负责「是不是能进后台」，
 * 方法级别的 hasAuthority 才是真正的权限判断。这样审核员可以进后台
 * （类级别放行），但打不开权限分配页（缺少 role:manage）。</p>
 *
 * <p>权限变更即时生效，无需重新登录：JwtAuthenticationFilter 每个请求
 * 都会重新按角色查一次 sys_role_permission，不会缓存到 token 里。</p>
 */
@RestController
@RequestMapping("/api/admin/permission")
@PreAuthorize("hasAnyRole('ADMIN', 'AUDITOR')")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    /**
     * 全部权限清单（供页面渲染复选框）
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('role:manage')")
    public Result<List<Permission>> listAllPermissions() {
        return Result.success(permissionService.getAllPermissions());
    }

    /**
     * 全部角色及其已有权限（供页面渲染左侧角色列表与打勾状态）
     */
    @GetMapping("/roles")
    @PreAuthorize("hasAnyAuthority('role:manage', 'role:assign')")
    public Result<List<RolePermissionVO>> listRolePermissions() {
        List<RolePermissionVO> result = new ArrayList<>();
        for (RoleEnum role : RoleEnum.values()) {
            List<Long> ids = permissionService.getPermissionIdsByRole(role.name());
            result.add(new RolePermissionVO(
                    role.name(),
                    role.getName(),
                    role.getDescription(),
                    ids
            ));
        }
        return Result.success(result);
    }

    /**
     * 保存某个角色的权限分配（整体覆盖）
     */
    @PutMapping("/role/{roleCode}")
    @LogAnnotation(value = "保存角色权限分配", operation = "UPDATE")
    @PreAuthorize("hasAuthority('role:assign')")
    public Result<String> saveRolePermissions(@PathVariable String roleCode,
                                              @RequestBody RolePermissionSaveDTO dto) {
        try {
            int count = permissionService.saveRolePermissions(
                    roleCode,
                    dto == null ? null : dto.getPermissionIds()
            );
            return Result.success("已保存，该角色当前拥有 " + count + " 项权限", null);
        } catch (IllegalArgumentException e) {
            return Result.fail(400, e.getMessage());
        }
    }
}
