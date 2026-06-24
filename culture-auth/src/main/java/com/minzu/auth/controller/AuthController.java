package com.minzu.auth.controller;

import com.minzu.auth.entity.User;
import com.minzu.auth.service.UserService;
import com.minzu.common.exception.BizException;
import com.minzu.common.result.ErrorCode;
import com.minzu.common.result.Result;
import com.minzu.common.utils.JwtUtils;
import com.minzu.common.utils.PasswordEncoder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    private final JwtUtils jwtUtils;
    
    @Value("${jwt.expiration:7200000}")
    private Long expiration;
    
    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("用户登录: username={}", request.getUsername());
        
        // 查询用户
        User user = userService.getByUsername(request.getUsername());
        if (user == null) {
            throw new BizException(ErrorCode.PARAM_ERROR.getCode(), "用户名或密码错误");
        }
        
        // 验证密码
        if (!PasswordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BizException(ErrorCode.PARAM_ERROR.getCode(), "用户名或密码错误");
        }
        
        // 生成 Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setExpiresIn(expiration / 1000);
        response.setUser(new LoginResponse.UserInfo(user.getId(), user.getUsername(), user.getRole()));
        
        log.info("用户登录成功: userId={}", user.getId());
        return Result.success(response);
    }
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    public Result<LoginResponse.UserInfo> getCurrentUser() {
        // 从 Security Context 获取用户信息（在过滤器中已设置）
        Long userId = SecurityContext.getCurrentUserId();
        String username = SecurityContext.getCurrentUsername();
        String role = SecurityContext.getCurrentRole();
        
        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo(userId, username, role);
        return Result.success(userInfo);
    }
    
    /**
     * 注销
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        // JWT 无状态，直接通知客户端清除 Token
        return Result.success("注销成功");
    }
}
