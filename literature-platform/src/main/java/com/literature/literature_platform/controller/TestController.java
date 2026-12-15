package com.literature.literature_platform.controller;

import com.literature.literature_platform.util.Result;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/user")
    @PreAuthorize("hasAuthority('user:list')")
    public Result<?> testUserPermission() {
        return Result.success("你有用户管理权限！", null);
    }

    @GetMapping("/article")
    @PreAuthorize("hasAuthority('article:list')")
    public Result<?> testArticlePermission() {
        return Result.success("你有作品管理权限！", null);
    }

    @GetMapping("/admin")
    @PreAuthorize("hasAuthority('user:manage')")
    public Result<?> testAdminRole() {
        return Result.success("你是管理员！", null);
    }
}