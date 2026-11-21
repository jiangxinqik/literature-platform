package com.literature.literature_platform.service;

import com.literature.literature_platform.entity.Banner;
import java.util.List;

public interface BannerService {

    /**
     * 查询所有轮播图
     */
    List<Banner> getAllBanners();

    /**
     * 查询启用的轮播图（首页展示）
     */
    List<Banner> getEnabledBanners();

    /**
     * 根据ID查询
     */
    Banner getBannerById(Long id);

    /**
     * 新增轮播图
     */
    boolean addBanner(Banner banner);

    /**
     * 更新轮播图
     */
    boolean updateBanner(Banner banner);

    /**
     * 删除轮播图
     */
    boolean deleteBanner(Long id);

    /**
     * 更新状态
     */
    boolean updateStatus(Long id, Integer status);
}