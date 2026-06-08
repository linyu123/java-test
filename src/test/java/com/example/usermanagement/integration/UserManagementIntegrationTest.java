package com.example.usermanagement.integration;

import com.example.usermanagement.dto.CreateUserRequest;
import com.example.usermanagement.dto.UpdateUserRequest;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.mapper.UserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 用户管理系统集成测试
 * 使用@SpringBootTest启动完整的Spring应用上下文
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("用户管理系统集成测试")
class UserManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ObjectMapper objectMapper;

    private CreateUserRequest createUserRequest;
    private UpdateUserRequest updateUserRequest;

    @BeforeEach
    void setUp() {
        // 清理数据库
        userMapper.findAll().forEach(user -> userMapper.deleteById(user.getId()));
        
        createUserRequest = new CreateUserRequest("testuser", "test@example.com", "Test User", 25);
        updateUserRequest = new UpdateUserRequest("updateduser", "updated@example.com", "Updated User", 30);
    }

    @Test
    @DisplayName("完整的用户生命周期测试")
    void completeUserLifecycleTest() throws Exception {
        // 1. 创建用户
        String createResponse = mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createUserRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(createUserRequest.getUsername()))
                .andExpect(jsonPath("$.email").value(createUserRequest.getEmail()))
                .andExpect(jsonPath("$.fullName").value(createUserRequest.getFullName()))
                .andExpect(jsonPath("$.age").value(createUserRequest.getAge()))
                .andExpect(jsonPath("$.id").exists())
                .andReturn().getResponse().getContentAsString();

        // 提取用户ID
        Long userId = objectMapper.readTree(createResponse).get("id").asLong();

        // 2. 根据ID获取用户
        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.username").value(createUserRequest.getUsername()))
                .andExpect(jsonPath("$.email").value(createUserRequest.getEmail()));

        // 3. 更新用户
        mockMvc.perform(put("/api/users/{id}", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateUserRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.username").value(updateUserRequest.getUsername()))
                .andExpect(jsonPath("$.email").value(updateUserRequest.getEmail()))
                .andExpect(jsonPath("$.fullName").value(updateUserRequest.getFullName()))
                .andExpect(jsonPath("$.age").value(updateUserRequest.getAge()));

        // 4. 验证用户是否存在
        mockMvc.perform(get("/api/users/{id}/exists", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(true));

        // 5. 获取所有用户
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(userId))
                .andExpect(jsonPath("$[0].username").value(updateUserRequest.getUsername()));

        // 6. 删除用户
        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isNoContent());

        // 7. 验证用户已被删除
        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/users/{id}/exists", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(false));
    }

    @Test
    @DisplayName("创建重复用户名用户 - 应该失败")
    void createDuplicateUsername_ShouldFail() throws Exception {
        // 1. 创建第一个用户
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createUserRequest)))
                .andExpect(status().isCreated());

        // 2. 尝试创建相同用户名的用户
        CreateUserRequest duplicateRequest = new CreateUserRequest(
                createUserRequest.getUsername(), // 相同用户名
                "different@example.com", // 不同邮箱
                "Different User",
                30
        );

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(duplicateRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("用户已存在"))
                .andExpect(jsonPath("$.message", containsString("用户名已存在")));
    }

    @Test
    @DisplayName("创建重复邮箱用户 - 应该失败")
    void createDuplicateEmail_ShouldFail() throws Exception {
        // 1. 创建第一个用户
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createUserRequest)))
                .andExpect(status().isCreated());

        // 2. 尝试创建相同邮箱的用户
        CreateUserRequest duplicateRequest = new CreateUserRequest(
                "differentuser", // 不同用户名
                createUserRequest.getEmail(), // 相同邮箱
                "Different User",
                30
        );

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(duplicateRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("用户已存在"))
                .andExpect(jsonPath("$.message", containsString("邮箱已存在")));
    }

    @Test
    @DisplayName("分页功能测试")
    void paginationTest() throws Exception {
        // 1. 创建多个用户
        for (int i = 1; i <= 5; i++) {
            CreateUserRequest request = new CreateUserRequest(
                    "user" + i,
                    "user" + i + "@example.com",
                    "User " + i,
                    20 + i
            );
            mockMvc.perform(post("/api/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        // 2. 测试第一页
        mockMvc.perform(get("/api/users/page")
                .param("page", "0")
                .param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.users", hasSize(3)))
                .andExpect(jsonPath("$.totalUsers").value(5))
                .andExpect(jsonPath("$.currentPage").value(0))
                .andExpect(jsonPath("$.pageSize").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));

        // 3. 测试第二页
        mockMvc.perform(get("/api/users/page")
                .param("page", "1")
                .param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.users", hasSize(2)))
                .andExpect(jsonPath("$.totalUsers").value(5))
                .andExpect(jsonPath("$.currentPage").value(1))
                .andExpect(jsonPath("$.pageSize").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    @DisplayName("参数验证测试")
    void validationTest() throws Exception {
        // 测试无效的创建用户请求
        CreateUserRequest invalidRequest = new CreateUserRequest(
                "", // 空用户名
                "invalid-email", // 无效邮箱
                "", // 空姓名
                -1 // 无效年龄
        );

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("参数验证失败"))
                .andExpect(jsonPath("$.validationErrors").exists())
                .andExpect(jsonPath("$.validationErrors.username").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.fullName").exists())
                .andExpect(jsonPath("$.validationErrors.age").exists());
    }

    @Test
    @DisplayName("更新不存在的用户 - 应该失败")
    void updateNonExistentUser_ShouldFail() throws Exception {
        Long nonExistentId = 999L;

        mockMvc.perform(put("/api/users/{id}", nonExistentId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateUserRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("用户未找到"));
    }

    @Test
    @DisplayName("删除不存在的用户 - 应该失败")
    void deleteNonExistentUser_ShouldFail() throws Exception {
        Long nonExistentId = 999L;

        mockMvc.perform(delete("/api/users/{id}", nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("用户未找到"));
    }

    @Test
    @DisplayName("部分更新用户测试")
    void partialUpdateTest() throws Exception {
        // 1. 创建用户
        String createResponse = mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createUserRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long userId = objectMapper.readTree(createResponse).get("id").asLong();

        // 2. 只更新年龄
        UpdateUserRequest partialUpdate = new UpdateUserRequest();
        partialUpdate.setAge(35);

        mockMvc.perform(put("/api/users/{id}", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(partialUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.username").value(createUserRequest.getUsername())) // 保持不变
                .andExpect(jsonPath("$.email").value(createUserRequest.getEmail())) // 保持不变
                .andExpect(jsonPath("$.fullName").value(createUserRequest.getFullName())) // 保持不变
                .andExpect(jsonPath("$.age").value(35)); // 已更新
    }

    @Test
    @DisplayName("更新用户时用户名冲突测试")
    void updateUserUsernameConflict_ShouldFail() throws Exception {
        // 1. 创建第一个用户
        String firstResponse = mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createUserRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long firstUserId = objectMapper.readTree(firstResponse).get("id").asLong();

        // 2. 创建第二个用户
        CreateUserRequest secondUserRequest = new CreateUserRequest(
                "seconduser",
                "second@example.com",
                "Second User",
                30
        );
        
        String secondResponse = mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(secondUserRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long secondUserId = objectMapper.readTree(secondResponse).get("id").asLong();

        // 3. 尝试将第二个用户的用户名更新为第一个用户的用户名
        UpdateUserRequest conflictUpdate = new UpdateUserRequest();
        conflictUpdate.setUsername(createUserRequest.getUsername());

        mockMvc.perform(put("/api/users/{id}", secondUserId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(conflictUpdate)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("用户已存在"))
                .andExpect(jsonPath("$.message", containsString("用户名已存在")));
    }
}