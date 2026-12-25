package com.toymall.controller;

import com.toymall.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.toymall.entity.*;
import com.toymall.mapper.*;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private BannerMapper bannerMapper;

    @Autowired
    private SellerMapper sellerMapper;

    @PostMapping
    public Result<Map<String, Object>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "type", defaultValue = "general") String type,
            @RequestParam(value = "id", required = false) Long id) {

        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        try {
            // 将图片转为 Base64
            byte[] imageBytes = file.getBytes();
            String base64Data = Base64.getEncoder().encodeToString(imageBytes);

            // 获取文件类型
            String contentType = file.getContentType();
            String base64WithPrefix = "data:" + contentType + ";base64," + base64Data;

            // 根据类型存储到对应的表
            switch (type) {
                case "avatar":
                    if (id != null) {
                        User user = userMapper.selectById(id);
                        if (user != null) {
                            user.setAvatar(base64WithPrefix);
                            userMapper.updateById(user);
                            Map<String, Object> result = new HashMap<>();
                            result.put("url", base64WithPrefix);
                            result.put("type", "avatar");
                            return Result.success(result);
                        }
                    }
                    break;

                case "product":
                    if (id != null) {
                        Product product = productMapper.selectById(id);
                        if (product != null) {
                            product.setImage(base64WithPrefix);
                            productMapper.updateById(product);
                            Map<String, Object> result = new HashMap<>();
                            result.put("url", base64WithPrefix);
                            result.put("type", "product");
                            return Result.success(result);
                        }
                    }
                    break;

                case "banner":
                    if (id != null) {
                        Banner banner = bannerMapper.selectById(id);
                        if (banner != null) {
                            banner.setImage(base64WithPrefix);
                            bannerMapper.updateById(banner);
                            Map<String, Object> result = new HashMap<>();
                            result.put("url", base64WithPrefix);
                            result.put("type", "banner");
                            return Result.success(result);
                        }
                    }
                    break;

                case "seller":
                    if (id != null) {
                        Seller seller = sellerMapper.selectById(id);
                        if (seller != null) {
                            seller.setLogo(base64WithPrefix);
                            sellerMapper.updateById(seller);
                            Map<String, Object> result = new HashMap<>();
                            result.put("url", base64WithPrefix);
                            result.put("type", "seller");
                            return Result.success(result);
                        }
                    }
                    break;

                default:
                    // 返回 Base64 数据供前端使用
                    Map<String, Object> result = new HashMap<>();
                    result.put("url", base64WithPrefix);
                    result.put("type", "general");
                    return Result.success(result);
            }

            // 通用上传，返回 Base64 数据
            Map<String, Object> result = new HashMap<>();
            result.put("url", base64WithPrefix);
            result.put("type", type);
            return Result.success(result);

        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    @GetMapping("/image/{type}/{id}")
    public Result<String> getImage(
            @PathVariable String type,
            @PathVariable Long id) {

        String imageData = null;

        switch (type) {
            case "avatar":
                User user = userMapper.selectById(id);
                if (user != null) {
                    imageData = user.getAvatar();
                }
                break;

            case "product":
                Product product = productMapper.selectById(id);
                if (product != null) {
                    imageData = product.getImage();
                }
                break;

            case "banner":
                Banner banner = bannerMapper.selectById(id);
                if (banner != null) {
                    imageData = banner.getImage();
                }
                break;

            case "seller":
                Seller seller = sellerMapper.selectById(id);
                if (seller != null) {
                    imageData = seller.getLogo();
                }
                break;
        }

        if (imageData != null) {
            return Result.success(imageData);
        } else {
            return Result.error("图片不存在");
        }
    }
}
