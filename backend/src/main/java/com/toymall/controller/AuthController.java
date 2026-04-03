package com.toymall.controller;

import com.toymall.common.Result;
import com.toymall.dto.LoginRequest;
import com.toymall.dto.RegisterRequest;
import com.toymall.dto.UserInfoVO;
import com.toymall.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Map<String, Object> result = userService.login(request);
        return Result.success(result);
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        Map<String, Object> result = userService.register(request);
        return Result.success(result);
    }

    @GetMapping("/info")
    public Result<UserInfoVO> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserInfoVO userInfo = userService.getUserInfo(userId);
        return Result.success(userInfo);
    }

    @PutMapping("/info")
    public Result<UserInfoVO> updateUserInfo(HttpServletRequest request, @RequestBody UserInfoVO vo) {
        Long userId = (Long) request.getAttribute("userId");
        UserInfoVO updated = userService.updateUserInfo(userId, vo);
        return Result.success(updated);
    }

    @PutMapping("/info/avatar")
    public Result<UserInfoVO> updateAvatar(HttpServletRequest request,
            @RequestParam("avatar") MultipartFile avatar,
            @RequestParam(value = "nickname", required = false) String nickname,
            @RequestParam(value = "gender", required = false) Integer gender) {
        Long userId = (Long) request.getAttribute("userId");
        UserInfoVO updated = userService.updateAvatar(userId, avatar, nickname, gender);
        return Result.success(updated);
    }

    @PostMapping("/changePassword")
    public Result<Void> changePassword(HttpServletRequest request, @RequestBody Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        userService.changePassword(userId, oldPassword, newPassword);
        return Result.success();
    }
}
