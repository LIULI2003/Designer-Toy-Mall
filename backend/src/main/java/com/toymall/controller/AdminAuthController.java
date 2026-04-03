package com.toymall.controller;

import com.toymall.common.Result;
import com.toymall.dto.LoginRequest;
import com.toymall.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {
    
    private final AdminUserService adminUserService;
    
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Map<String, Object> result = adminUserService.login(request);
        return Result.success(result);
    }
}
