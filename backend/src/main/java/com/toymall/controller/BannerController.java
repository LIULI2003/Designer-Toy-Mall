package com.toymall.controller;

import com.toymall.common.Result;
import com.toymall.entity.Banner;
import com.toymall.service.BannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BannerController {
    
    private final BannerService bannerService;
    
    @GetMapping("/banners")
    public Result<List<Banner>> getBannerList() {
        List<Banner> list = bannerService.getBannerList();
        return Result.success(list);
    }
}
