package com.toymall.controller;

import com.toymall.common.Result;
import com.toymall.dto.LoginRequest;
import com.toymall.service.SellerUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/seller/auth")
@RequiredArgsConstructor
public class SellerAuthController {

    private final SellerUserService sellerUserService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Map<String, Object> result = sellerUserService.login(request);
        return Result.success(result);
    }
}