package com.example.student.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.student.dto.*;
import com.example.student.entity.User;
import com.example.student.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Value("${jwt.expiration}")
    private Long jwtExpiration;
    
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public ApiResponse<AuthResponse> register(RegisterRequest request) {
        // 验证用户名和密码
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return ApiResponse.error("用户名不能为空");
        }
        if (request.getPassword() == null || request.getPassword().length() < 6) {
            return ApiResponse.error("密码长度不能少于6位");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return ApiResponse.error("两次密码输入不一致");
        }
        
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User existingUser = userRepository.selectOne(wrapper);
        if (existingUser != null) {
            return ApiResponse.error("用户名已存在");
        }
        
        // 创建新用户，默认角色为普通用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");
        
        userRepository.insert(user);
        
        return ApiResponse.success("注册成功", null);
    }
    
    public ApiResponse<AuthResponse> login(LoginRequest request) {
        // 查找用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User user = userRepository.selectOne(wrapper);
        
        if (user == null) {
            return ApiResponse.error("用户不存在");
        }
        
        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ApiResponse.error("密码错误");
        }
        
        // 生成 JWT Token
        String token = generateToken(user.getId(), user.getUsername(), user.getRole());
        
        return ApiResponse.success(AuthResponse.success(token, user.getUsername(), user.getRole()));
    }
    
    public User getUserByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return userRepository.selectOne(wrapper);
    }
    
    public ApiResponse<AuthResponse> switchRole(String username, String targetRole) {
        User user = getUserByUsername(username);
        if (user == null) {
            return ApiResponse.error("用户不存在");
        }
        
        if (!"ADMIN".equals(targetRole) && !"USER".equals(targetRole)) {
            return ApiResponse.error("无效的角色");
        }
        
        user.setRole(targetRole);
        userRepository.updateById(user);
        
        // 重新生成 token
        String token = generateToken(user.getId(), user.getUsername(), user.getRole());
        
        return ApiResponse.success(AuthResponse.success(token, user.getUsername(), user.getRole()));
    }
    
    private String generateToken(Long userId, String username, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);
        
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        return Jwts.builder()
                .subject(username)
                .claim("userId", userId)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }
}