package com.example.student.controller;

import com.example.student.dto.*;
import com.example.student.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    private final UserService userService;
    
    public AuthController(UserService userService) {
        this.userService = userService;
    }
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@RequestBody RegisterRequest request) {
        ApiResponse<AuthResponse> response = userService.register(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request) {
        ApiResponse<AuthResponse> response = userService.login(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/switch-role")
    public ResponseEntity<ApiResponse<AuthResponse>> switchRole(
            @RequestBody SwitchRoleRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        ApiResponse<AuthResponse> response = userService.switchRole(username, request.getTargetRole());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthResponse>> getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        var user = userService.getUserByUsername(username);
        if (user == null) {
            return ResponseEntity.ok(ApiResponse.error("用户不存在"));
        }
        AuthResponse authResponse = new AuthResponse(null, user.getUsername(), user.getRole(), "获取成功");
        return ResponseEntity.ok(ApiResponse.success(authResponse));
    }
}