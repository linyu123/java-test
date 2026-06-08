package com.example.usermanagement.controller;

import com.example.usermanagement.dto.CreateUserRequest;
import com.example.usermanagement.dto.UpdateUserRequest;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.exception.GlobalExceptionHandler;
import com.example.usermanagement.exception.UserAlreadyExistsException;
import com.example.usermanagement.exception.UserNotFoundException;
import com.example.usermanagement.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * UserController Web层测试
 * 使用MockMvc独立设置，避免Spring Context加载问题
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserController Web层测试")
class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private ObjectMapper objectMapper;

    private User testUser;
    private CreateUserRequest createUserRequest;
    private UpdateUserRequest updateUserRequest;

    @BeforeEach
    void setUp() {
        // 设置MockMvc，包含全局异常处理器
        mockMvc = MockMvcBuilders
                .standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        
        // 初始化ObjectMapper
        objectMapper = new ObjectMapper();
        
        // 初始化测试数据
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setFullName("Test User");
        testUser.setAge(25);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());

        createUserRequest = new CreateUserRequest("testuser", "test@example.com", "Test User", 25);
        updateUserRequest = new UpdateUserRequest("updateduser", "updated@example.com", "Updated User", 30);
    }

    @Test
    @DisplayName("创建用户 - 成功")
    void createUser_Success() throws Exception {
        // Arrange
        when(userService.createUser(any(CreateUserRequest.class))).thenReturn(testUser);

        // Act & Assert
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createUserRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(testUser.getId()))
                .andExpect(jsonPath("$.username").value(testUser.getUsername()))
                .andExpect(jsonPath("$.email").value(testUser.getEmail()))
                .andExpect(jsonPath("$.fullName").value(testUser.getFullName()))
                .andExpect(jsonPath("$.age").value(testUser.getAge()));

        verify(userService).createUser(any(CreateUserRequest.class));
    }

    @Test
    @DisplayName("创建用户 - 参数验证失败")
    void createUser_ValidationFailure() throws Exception {
        // Arrange
        CreateUserRequest invalidRequest = new CreateUserRequest("", "invalid-email", "", -1);

        // Act & Assert
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("参数验证失败"))
                .andExpect(jsonPath("$.validationErrors").exists());

        verify(userService, never()).createUser(any(CreateUserRequest.class));
    }

    @Test
    @DisplayName("创建用户 - 用户已存在")
    void createUser_UserAlreadyExists() throws Exception {
        // Arrange
        when(userService.createUser(any(CreateUserRequest.class)))
                .thenThrow(new UserAlreadyExistsException("用户名已存在: testuser"));

        // Act & Assert
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createUserRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("用户已存在"))
                .andExpect(jsonPath("$.message").value("用户名已存在: testuser"));

        verify(userService).createUser(any(CreateUserRequest.class));
    }

    @Test
    @DisplayName("根据ID获取用户 - 成功")
    void getUserById_Success() throws Exception {
        // Arrange
        Long userId = 1L;
        when(userService.getUserById(userId)).thenReturn(testUser);

        // Act & Assert
        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testUser.getId()))
                .andExpect(jsonPath("$.username").value(testUser.getUsername()))
                .andExpect(jsonPath("$.email").value(testUser.getEmail()));

        verify(userService).getUserById(userId);
    }

    @Test
    @DisplayName("根据ID获取用户 - 用户不存在")
    void getUserById_UserNotFound() throws Exception {
        // Arrange
        Long userId = 999L;
        when(userService.getUserById(userId)).thenThrow(new UserNotFoundException(userId));

        // Act & Assert
        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("用户未找到"));

        verify(userService).getUserById(userId);
    }

    @Test
    @DisplayName("获取所有用户 - 成功")
    void getAllUsers_Success() throws Exception {
        // Arrange
        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("user2");
        user2.setEmail("user2@example.com");
        
        List<User> users = Arrays.asList(testUser, user2);
        when(userService.getAllUsers()).thenReturn(users);

        // Act & Assert
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(testUser.getId()))
                .andExpect(jsonPath("$[0].username").value(testUser.getUsername()))
                .andExpect(jsonPath("$[1].id").value(user2.getId()))
                .andExpect(jsonPath("$[1].username").value(user2.getUsername()));

        verify(userService).getAllUsers();
    }

    @Test
    @DisplayName("分页获取用户 - 成功")
    void getUsersWithPagination_Success() throws Exception {
        // Arrange
        List<User> users = Arrays.asList(testUser);
        when(userService.getUsersWithPagination(0, 10)).thenReturn(users);
        when(userService.getUserCount()).thenReturn(1L);

        // Act & Assert
        mockMvc.perform(get("/api/users/page")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.users", hasSize(1)))
                .andExpect(jsonPath("$.users[0].id").value(testUser.getId()))
                .andExpect(jsonPath("$.totalUsers").value(1))
                .andExpect(jsonPath("$.currentPage").value(0))
                .andExpect(jsonPath("$.pageSize").value(10))
                .andExpect(jsonPath("$.totalPages").value(1));

        verify(userService).getUsersWithPagination(0, 10);
        verify(userService).getUserCount();
    }

    @Test
    @DisplayName("更新用户 - 成功")
    void updateUser_Success() throws Exception {
        // Arrange
        Long userId = 1L;
        User updatedUser = new User();
        updatedUser.setId(userId);
        updatedUser.setUsername(updateUserRequest.getUsername());
        updatedUser.setEmail(updateUserRequest.getEmail());
        updatedUser.setFullName(updateUserRequest.getFullName());
        updatedUser.setAge(updateUserRequest.getAge());

        when(userService.updateUser(eq(userId), any(UpdateUserRequest.class))).thenReturn(updatedUser);

        // Act & Assert
        mockMvc.perform(put("/api/users/{id}", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateUserRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.username").value(updateUserRequest.getUsername()))
                .andExpect(jsonPath("$.email").value(updateUserRequest.getEmail()));

        verify(userService).updateUser(eq(userId), any(UpdateUserRequest.class));
    }

    @Test
    @DisplayName("更新用户 - 用户不存在")
    void updateUser_UserNotFound() throws Exception {
        // Arrange
        Long userId = 999L;
        when(userService.updateUser(eq(userId), any(UpdateUserRequest.class)))
                .thenThrow(new UserNotFoundException(userId));

        // Act & Assert
        mockMvc.perform(put("/api/users/{id}", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateUserRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("用户未找到"));

        verify(userService).updateUser(eq(userId), any(UpdateUserRequest.class));
    }

    @Test
    @DisplayName("删除用户 - 成功")
    void deleteUser_Success() throws Exception {
        // Arrange
        Long userId = 1L;
        doNothing().when(userService).deleteUser(userId);

        // Act & Assert
        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(userId);
    }

    @Test
    @DisplayName("删除用户 - 用户不存在")
    void deleteUser_UserNotFound() throws Exception {
        // Arrange
        Long userId = 999L;
        doThrow(new UserNotFoundException(userId)).when(userService).deleteUser(userId);

        // Act & Assert
        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("用户未找到"));

        verify(userService).deleteUser(userId);
    }

    @Test
    @DisplayName("检查用户是否存在 - 存在")
    void checkUserExists_True() throws Exception {
        // Arrange
        Long userId = 1L;
        when(userService.userExists(userId)).thenReturn(true);

        // Act & Assert
        mockMvc.perform(get("/api/users/{id}/exists", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(true));

        verify(userService).userExists(userId);
    }

    @Test
    @DisplayName("检查用户是否存在 - 不存在")
    void checkUserExists_False() throws Exception {
        // Arrange
        Long userId = 999L;
        when(userService.userExists(userId)).thenReturn(false);

        // Act & Assert
        mockMvc.perform(get("/api/users/{id}/exists", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(false));

        verify(userService).userExists(userId);
    }
}