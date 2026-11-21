package com.literature.literature_platform.controller;

import com.literature.literature_platform.entity.Banner;
import com.literature.literature_platform.service.BannerService;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 轮播图 Controller
 */
@RestController
@RequestMapping("/api/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 🆕 获取当前用户角色（游客为 null）
     */
    private String getCurrentUserRole(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                return jwtUtil.getRole(token);
            }
        } catch (Exception e) {
            System.out.println("获取用户角色失败");
        }
        return null;
    }

    /**
     * 获取所有轮播图（后台管理用）
     */
    @GetMapping("/list")
    public Result<List<Banner>> list() {
        List<Banner> list = bannerService.getAllBanners();
        return Result.success(list);
    }

    /**
     * 获取启用的轮播图（首页展示）
     */
    @GetMapping("/enabled")
    public Result<List<Banner>> enabled() {
        List<Banner> list = bannerService.getEnabledBanners();
        return Result.success(list);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<Banner> getById(@PathVariable Long id) {
        Banner banner = bannerService.getBannerById(id);
        if (banner == null) {
            return Result.fail(404, "轮播图不存在");
        }
        return Result.success(banner);
    }

    /**
     * 新增轮播图
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody Banner banner, HttpServletRequest request) {
        if (!"ADMIN".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "无权限新增轮播图");
        }
        if (banner.getImageUrl() == null || banner.getImageUrl().trim().isEmpty()) {
            return Result.fail(400, "图片地址不能为空");
        }
        boolean success = bannerService.addBanner(banner);
        if (success) {
            return Result.success("添加成功");
        } else {
            return Result.fail(400, "添加失败");
        }
    }

    /**
     * 更新轮播图
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody Banner banner, HttpServletRequest request) {
        if (!"ADMIN".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "无权限更新轮播图");
        }
        if (banner.getId() == null) {
            return Result.fail(400, "ID不能为空");
        }
        if (bannerService.getBannerById(banner.getId()) == null) {
            return Result.fail(404, "轮播图不存在");
        }
        boolean success = bannerService.updateBanner(banner);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.fail(400, "更新失败");
        }
    }

    /**
     * 删除轮播图
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id, HttpServletRequest request) {
        if (!"ADMIN".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "无权限删除轮播图");
        }
        if (bannerService.getBannerById(id) == null) {
            return Result.fail(404, "轮播图不存在");
        }
        boolean success = bannerService.deleteBanner(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.fail(400, "删除失败");
        }
    }

    /**
     * 更新状态
     */
    @PutMapping("/status/{id}")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        if (!"ADMIN".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "无权限更新轮播图状态");
        }
        if (bannerService.getBannerById(id) == null) {
            return Result.fail(404, "轮播图不存在");
        }
        boolean success = bannerService.updateStatus(id, status);
        if (success) {
            return Result.success("状态更新成功");
        } else {
            return Result.fail(400, "状态更新失败");
        }
    }
}