package com.literature.literature_platform.controller;

import com.literature.literature_platform.entity.Banner;
import com.literature.literature_platform.service.BannerService;
import com.literature.literature_platform.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 轮播图 Controller
 *
 * <p>写操作权限统一走 {@code @PreAuthorize("hasRole('ADMIN')")}（F2）：
 * 由 Spring Security 在方法执行前判断，方法体里不再手写角色 if。
 * 拒绝时抛 AccessDeniedException，被 GlobalExceptionHandler 转成 HTTP 403 + {@code {code:403,msg:...}}。
 */
@RestController
@RequestMapping("/api/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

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
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add")
    public Result<String> add(@RequestBody Banner banner) {
        if (banner.getImageUrl() == null || banner.getImageUrl().trim().isEmpty()) {
            return Result.fail(400, "图片地址不能为空");
        }
        boolean success = bannerService.addBanner(banner);
        if (success) {
            return Result.success("添加成功", null);
        } else {
            return Result.fail(400, "添加失败");
        }
    }

    /**
     * 更新轮播图
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/update")
    public Result<String> update(@RequestBody Banner banner) {
        if (banner.getId() == null) {
            return Result.fail(400, "ID不能为空");
        }
        if (bannerService.getBannerById(banner.getId()) == null) {
            return Result.fail(404, "轮播图不存在");
        }
        boolean success = bannerService.updateBanner(banner);
        if (success) {
            return Result.success("更新成功", null);
        } else {
            return Result.fail(400, "更新失败");
        }
    }

    /**
     * 删除轮播图
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        if (bannerService.getBannerById(id) == null) {
            return Result.fail(404, "轮播图不存在");
        }
        boolean success = bannerService.deleteBanner(id);
        if (success) {
            return Result.success("删除成功", null);
        } else {
            return Result.fail(400, "删除失败");
        }
    }

    /**
     * 更新状态
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/status/{id}")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        if (bannerService.getBannerById(id) == null) {
            return Result.fail(404, "轮播图不存在");
        }
        boolean success = bannerService.updateStatus(id, status);
        if (success) {
            return Result.success("状态更新成功", null);
        } else {
            return Result.fail(400, "状态更新失败");
        }
    }
}
