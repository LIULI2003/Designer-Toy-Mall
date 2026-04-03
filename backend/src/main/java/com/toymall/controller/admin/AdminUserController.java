package com.toymall.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.toymall.common.Result;
import com.toymall.entity.User;
import com.toymall.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {
    
    private final UserService userService;
    
    @GetMapping
    public Result<IPage<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        IPage<User> list = userService.getUserList(page, size, keyword);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<User> getUserDetail(@PathVariable Long id) {
        User user = userService.getById(id);
        return Result.success(user);
    }
    
    @PutMapping("/{id}")
    public Result<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        userService.updateById(user);
        return Result.success(user);
    }

    @PutMapping("/status")
    public Result<Void> updateUserStatus(@RequestBody java.util.Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        User user = new User();
        user.setId(userId);
        user.setStatus(status == 1);
        userService.updateById(user);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success();
    }

    @GetMapping("/stats")
    public Result<java.util.Map<String, Long>> getUserStats() {
        long active = userService.lambdaQuery()
                .eq(User::getStatus, true)
                .count();
        long disabled = userService.lambdaQuery()
                .eq(User::getStatus, false)
                .count();
        java.util.Map<String, Long> stats = new java.util.HashMap<>();
        stats.put("active", active);
        stats.put("disabled", disabled);
        return Result.success(stats);
    }
}
