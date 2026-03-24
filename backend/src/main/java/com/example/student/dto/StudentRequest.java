package com.example.student.dto;

import lombok.Data;

@Data
public class StudentRequest {
    private String name;
    private Integer age;
    private String gender;
    private String studentNo;
    private String className;
    private String phone;
    private String email;
    private String address;
}