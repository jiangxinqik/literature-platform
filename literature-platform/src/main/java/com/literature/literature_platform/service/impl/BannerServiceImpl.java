package com.literature.literature_platform.service.impl;

import com.literature.literature_platform.entity.Banner;
import com.literature.literature_platform.mapper.BannerMapper;
import com.literature.literature_platform.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BannerServiceImpl implements BannerService {

    @Autowired
    private BannerMapper bannerMapper;

    @Override
    public List<Banner> getAllBanners() {
        return bannerMapper.selectAll();
    }

    @Override
    public List<Banner> getEnabledBanners() {
        return bannerMapper.selectEnabled();
    }

    @Override
    public Banner getBannerById(Long id) {
        return bannerMapper.selectById(id);
    }

    @Override
    public boolean addBanner(Banner banner) {
        // 默认启用
        if (banner.getStatus() == null) {
            banner.setStatus(1);
        }
        return bannerMapper.insert(banner) > 0;
    }

    @Override
    public boolean updateBanner(Banner banner) {
        Banner existing = bannerMapper.selectById(banner.getId());
        if (existing == null) {
            return false;
        }
        return bannerMapper.update(banner) > 0;
    }

    @Override
    public boolean deleteBanner(Long id) {
        Banner existing = bannerMapper.selectById(id);
        if (existing == null) {
            return false;
        }
        return bannerMapper.deleteById(id) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        Banner existing = bannerMapper.selectById(id);
        if (existing == null) {
            return false;
        }
        return bannerMapper.updateStatus(id, status) > 0;
    }
}