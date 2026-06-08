package com.example.usermanagement.dto;

import jakarta.validation.constraints.*;

/**
 * 更新用户请求DTO
 */
public class UpdateUserRequest {
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    private String username;

    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    @Size(min = 2, max = 100, message = "姓名长度必须在2-100个字符之间")
    private String fullName;

    @Min(value = 1, message = "年龄必须大于0")
    @Max(value = 150, message = "年龄不能超过150")
    private Integer age;

    // 默认构造函数
    public UpdateUserRequest() {}

    // 全参构造函数
    public UpdateUserRequest(String username, String email, String fullName, Integer age) {
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.age = age;
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }
}