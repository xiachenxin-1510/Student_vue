package com.example.student.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String username;
    private String role;
    private String message;
    
    public static AuthResponse success(String token, String username, String role) {
        return new AuthResponse(token, username, role, "登录成功");
    }
    
    public static AuthResponse error(String message) {
        return new AuthResponse(null, null, null, message);
    }
}