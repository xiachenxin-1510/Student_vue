package com.example.student.controller;

import com.example.student.dto.*;
import com.example.student.entity.Student;
import com.example.student.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {
    
    private final StudentService studentService;
    
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }
    
    // 分页查询学生列表
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<Student>>> getStudents(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword) {
        
        PageResult<Student> pageResult = studentService.getStudentsPage(current, size, keyword);
        return ResponseEntity.ok(ApiResponse.success(pageResult));
    }
    
    // 获取所有学生
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<Student>>> getAllStudents() {
        List<Student> students = studentService.getAllStudents();
        return ResponseEntity.ok(ApiResponse.success(students));
    }
    
    // 根据ID获取学生
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Student>> getStudent(@PathVariable Long id) {
        Student student = studentService.getStudentById(id);
        if (student == null) {
            return ResponseEntity.ok(ApiResponse.error("学生不存在"));
        }
        return ResponseEntity.ok(ApiResponse.success(student));
    }
    
    // 添加学生 - 超级用户和普通用户都可以添加
    @PostMapping
    public ResponseEntity<ApiResponse<Student>> addStudent(@RequestBody StudentRequest request) {
        return ResponseEntity.ok(studentService.addStudent(request));
    }
    
    // 更新学生信息 - 超级用户和普通用户都可以更新
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Student>> updateStudent(
            @PathVariable Long id,
            @RequestBody StudentRequest request) {
        return ResponseEntity.ok(studentService.updateStudent(id, request));
    }
    
    // 删除学生 - 只有超级用户可以删除
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.deleteStudent(id));
    }
    
    // 批量删除 - 只有超级用户可以删除
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteStudents(@RequestBody List<Long> ids) {
        return ResponseEntity.ok(studentService.deleteStudents(ids));
    }
}