package com.toymall.controller.admin;

import com.toymall.common.Result;
import com.toymall.entity.Banner;
import com.toymall.service.BannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/banners")
@RequiredArgsConstructor
public class AdminBannerController {
    
    private final BannerService bannerService;
    
    @GetMapping
    public Result<List<Banner>> getBannerList() {
        List<Banner> list = bannerService.list();
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Banner> getBannerDetail(@PathVariable Long id) {
        Banner banner = bannerService.getById(id);
        return Result.success(banner);
    }
    
    @PostMapping
    public Result<Banner> createBanner(@RequestBody Banner banner) {
        Banner result = bannerService.createBanner(banner);
        return Result.success(result);
    }
    
    @PutMapping("/{id}")
    public Result<Banner> updateBanner(@PathVariable Long id, @RequestBody Banner banner) {
        Banner result = bannerService.updateBanner(id, banner);
        return Result.success(result);
    }

    @PutMapping("/status")
    public Result<Void> updateBannerStatus(@RequestBody java.util.Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer statusValue = Integer.valueOf(params.get("status").toString());
        Banner banner = new Banner();
        banner.setId(id);
        banner.setStatus(statusValue == 1);
        bannerService.updateById(banner);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        bannerService.deleteBanner(id);
        return Result.success();
    }
}
