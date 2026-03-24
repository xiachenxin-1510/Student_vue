package com.example.student.dto;

import lombok.Data;

@Data
public class SwitchRoleRequest {
    private String targetRole;  // ADMIN 或 USER
}