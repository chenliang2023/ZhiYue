// src/main/java/com/example/demo/controller/UserController.java
package com.example.demo.controller;

import com.example.demo.service.UserService;
import com.example.demo.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ApiResponse<UserRegisterResponse> register(@RequestBody UserRegisterVO req) {
        try {
            UserRegisterResponse resp = userService.register(req);
            return ApiResponse.success(resp);
        } catch (Exception e) {
            return ApiResponse.error("400", e.getMessage());
        }
    }

    @PostMapping("/avatar/upload")
    public ApiResponse<AvatarUploadResponse> uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            AvatarUploadResponse resp = userService.uploadAvatar(file);
            return ApiResponse.success(resp);
        } catch (Exception e) {
            return ApiResponse.error("400", "上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ApiResponse<UserLoginResponse> login(@RequestBody UserLoginVO req) {
        try {
            UserLoginResponse resp = userService.login(req);
            return ApiResponse.success(resp);
        } catch (Exception e) {
            return ApiResponse.error("400", e.getMessage());
        }
    }


    /**
     * 2.5 更新用户信息
     * POST /api/user/update
     */
    @PostMapping("/update")
    public ApiResponse<Map<String, String>> updateUser(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody UserUpdateVO req) {
        try {
            Map<String, String> resp = userService.updateUser(authorization, req);
            return ApiResponse.success(resp);
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if ("未登录".equals(msg)) {
                return ApiResponse.error("401", msg);
            }
            return ApiResponse.error("400", msg);
        } catch (Exception e) {
            return ApiResponse.error("400", "更新用户信息失败: " + e.getMessage());
        }
    }


    /**
     * 2.6 根据 account（用户名或邮箱） 获取用户头像
     * GET /api/user/avatar?account=...
     */
    @GetMapping("/avatar")
    public ApiResponse<AvatarUploadResponse> getAvatar(@RequestParam("account") String account) {
        try {
            AvatarUploadResponse resp = userService.getAvatarByAccount(account);
            return ApiResponse.success(resp);
        } catch (RuntimeException e) {
            return ApiResponse.error("400", e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("400", "获取头像失败: " + e.getMessage());
        }
    }


    @GetMapping("/profile")
    public ApiResponse<UserProfileVO> profile(@RequestHeader(value = "Authorization", required = false) String authorization) {
        try {
            UserProfileVO vo = userService.getProfileByToken(authorization);
            return ApiResponse.success(vo);
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if ("未登录".equals(msg)) {
                return ApiResponse.error("401", msg);
            }
            return ApiResponse.error("500", "获取用户信息失败：" + msg);
        } catch (Exception e) {
            return ApiResponse.error("500", "获取用户信息失败：" + e.getMessage());
        }
    }
}
