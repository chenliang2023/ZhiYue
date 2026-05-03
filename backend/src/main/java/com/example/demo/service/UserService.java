// src/main/java/com/example/demo/service/UserService.java
package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.transaction.Transactional;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class UserService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private OssService ossService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Transactional
    public UserRegisterResponse register(UserRegisterVO req) {
        if (req.getUsername() == null || req.getEmail() == null || req.getPassword() == null) {
            throw new RuntimeException("参数缺失");
        }
        if (!EMAIL_PATTERN.matcher(req.getEmail()).matches()) {
            throw new RuntimeException("邮箱格式不正确");
        }
        if (req.getPassword().length() < 6) {
            throw new RuntimeException("密码长度至少6位");
        }
        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            throw new RuntimeException("用户名已存在");
        }
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("邮箱已被注册");
        }

        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setAvatarUrl(req.getAvatarUrl());
        userRepository.save(user);

        return new UserRegisterResponse(user.getUserId(), user.getUsername(), user.getEmail(), user.getAvatarUrl());
    }

    public UserLoginResponse login(UserLoginVO req) {
        if (req.getAccount() == null || req.getAccount().trim().isEmpty()) {
            throw new RuntimeException("参数缺失: account 不能为空");
        }
        if (req.getPassword() == null || req.getPassword().isEmpty()) {
            throw new RuntimeException("参数缺失: password 不能为空");
        }

        boolean isEmail = req.getAccount().contains("@");
        Optional<User> userOpt = isEmail
                ? userRepository.findByEmail(req.getAccount())
                : userRepository.findByUsername(req.getAccount());

        if (!userOpt.isPresent()) {
            String by = isEmail ? "邮箱" : "用户名";
            throw new RuntimeException("用户不存在: 未找到匹配的" + by + " = " + req.getAccount());
        }

        User user = userOpt.get();
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("密码错误: 提供的密码与账户不匹配");
        }

        String token = tokenService.generateToken(user.getUserId());
        return new UserLoginResponse(user.getUserId(), user.getUsername(), user.getEmail(), user.getAvatarUrl(), token);
    }



    /**
     * 更新当前登录用户的信息（displayName/email/bio/avatarUrl）
     */
    @org.springframework.transaction.annotation.Transactional
    public Map<String, String> updateUser(String authorization, UserUpdateVO req) {
        String userId = tokenService.getUserIdFromAuthorization(authorization)
                .orElseThrow(() -> new RuntimeException("未登录"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 如果修改邮箱，校验是否被其他用户占用
        if (req.getEmail() != null && !req.getEmail().equals(user.getEmail())) {
            Optional<User> byEmail = userRepository.findByEmail(req.getEmail());
            if (byEmail.isPresent() && !byEmail.get().getUserId().equals(userId)) {
                throw new RuntimeException("邮箱已被占用");
            }
            user.setEmail(req.getEmail());
        }
        //如果修改用户名，校验是否被其他用户占用
        if (req.getUsername() != null && !req.getUsername().equals(user.getUsername())) {
            Optional<User> byUsername = userRepository.findByUsername(req.getUsername());
            if (byUsername.isPresent() && !byUsername.get().getUserId().equals(userId)) {
                throw new RuntimeException("用户名已被占用");
            }
            user.setUsername(req.getUsername());
        }

        if (req.getPassword() != null) {
            user.setPasswordHash(req.getPassword());
        }
        if (req.getAvatarUrl() != null) {
            user.setAvatarUrl(req.getAvatarUrl());
        }

        userRepository.save(user);

        Map<String, String> resp = new HashMap<>();
        resp.put("msg", "用户信息更新成功");
        return resp;
    }


    /**
     * 根据 account（用户名或邮箱）获取用户头像 URL（必填）
     * 逻辑：若 account 包含 '@' 则按邮箱查找，否则按用户名查找
     */
    public AvatarUploadResponse getAvatarByAccount(String account) {
        if (account == null || account.isEmpty()) {
            throw new RuntimeException("account 必填");
        }

        Optional<User> uOpt;
        if (account.contains("@")) {
            uOpt = userRepository.findByEmail(account);
        } else {
            uOpt = userRepository.findByUsername(account);
        }

        User user = uOpt.orElseThrow(() -> new RuntimeException("用户不存在"));
        return new AvatarUploadResponse(user.getAvatarUrl());
    }


    public UserProfileVO getProfileByToken(String bearerToken) {
        String token = extractToken(bearerToken);
        String userId = tokenService.getUserIdByToken(token)
                .orElseThrow(() -> new RuntimeException("未登录"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return new UserProfileVO(user.getUserId(), user.getUsername(), user.getEmail(), user.getAvatarUrl(), user.getCreatedAt());
    }

    private String extractToken(String bearer) {
        if (bearer == null) throw new RuntimeException("未登录");
        if (bearer.startsWith("Bearer ")) {
            return bearer.substring(7);
        }
        return bearer;
    }


    /**
     * 头像上传：无需 token，不写入数据库，直接上传到 OSS 并返回 URL
     */
    public AvatarUploadResponse uploadAvatar(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("文件为空");
        }
        String url = ossService.uploadAvatar(file);
        return new AvatarUploadResponse(url);
    }
}
