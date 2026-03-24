package com.example.student.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.student.dto.ApiResponse;
import com.example.student.dto.PageResult;
import com.example.student.dto.StudentRequest;
import com.example.student.entity.Student;
import com.example.student.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {
    
    private final StudentRepository studentRepository;
    
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }
    
    // 分页查询学生列表
    public PageResult<Student> getStudentsPage(Long current, Long size, String keyword) {
        Page<Student> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(Student::getName, keyword)
                   .or()
                   .like(Student::getStudentNo, keyword)
                   .or()
                   .like(Student::getClassName, keyword);
        }
        wrapper.orderByDesc(Student::getCreateTime);
        
        Page<Student> result = studentRepository.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    // 获取所有学生（用于导出等场景）
    public List<Student> getAllStudents() {
        return studentRepository.selectList(null);
    }
    
    // 根据ID获取学生
    public Student getStudentById(Long id) {
        return studentRepository.selectById(id);
    }
    
    // 添加学生
    public ApiResponse<Student> addStudent(StudentRequest request) {
        // 验证学号是否已存在
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getStudentNo, request.getStudentNo());
        if (studentRepository.selectOne(wrapper) != null) {
            return ApiResponse.error("学号已存在");
        }
        
        Student student = new Student();
        student.setName(request.getName());
        student.setAge(request.getAge());
        student.setGender(request.getGender());
        student.setStudentNo(request.getStudentNo());
        student.setClassName(request.getClassName());
        student.setPhone(request.getPhone());
        student.setEmail(request.getEmail());
        student.setAddress(request.getAddress());
        
        studentRepository.insert(student);
        
        return ApiResponse.success("添加成功", student);
    }
    
    // 更新学生
    public ApiResponse<Student> updateStudent(Long id, StudentRequest request) {
        Student student = studentRepository.selectById(id);
        if (student == null) {
            return ApiResponse.error("学生不存在");
        }
        
        // 检查学号是否与其他学生重复
        if (request.getStudentNo() != null && !request.getStudentNo().equals(student.getStudentNo())) {
            LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Student::getStudentNo, request.getStudentNo()).ne(Student::getId, id);
            if (studentRepository.selectOne(wrapper) != null) {
                return ApiResponse.error("学号已存在");
            }
        }
        
        student.setName(request.getName());
        student.setAge(request.getAge());
        student.setGender(request.getGender());
        student.setStudentNo(request.getStudentNo());
        student.setClassName(request.getClassName());
        student.setPhone(request.getPhone());
        student.setEmail(request.getEmail());
        student.setAddress(request.getAddress());
        
        studentRepository.updateById(student);
        
        return ApiResponse.success("更新成功", student);
    }
    
    // 删除学生
    public ApiResponse<Void> deleteStudent(Long id) {
        Student student = studentRepository.selectById(id);
        if (student == null) {
            return ApiResponse.error("学生不存在");
        }
        
        studentRepository.deleteById(id);
        
        return ApiResponse.success("删除成功", null);
    }
    
    // 批量删除学生
    public ApiResponse<Void> deleteStudents(List<Long> ids) {
        studentRepository.deleteBatchIds(ids);
        return ApiResponse.success("批量删除成功", null);
    }
}