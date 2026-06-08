package com.example.usermanagement.service;

import com.example.usermanagement.dto.CreateUserRequest;
import com.example.usermanagement.dto.UpdateUserRequest;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.exception.UserAlreadyExistsException;
import com.example.usermanagement.exception.UserNotFoundException;
import com.example.usermanagement.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * UserService 纯单元测试
 * 使用 Mockito 模拟依赖，不启动Spring容器
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService 单元测试")
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private CreateUserRequest createUserRequest;
    private UpdateUserRequest updateUserRequest;

    @BeforeEach
    void setUp() {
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
    void createUser_Success() {
        // Arrange
        when(userMapper.findByUsername(createUserRequest.getUsername())).thenReturn(Optional.empty());
        when(userMapper.findByEmail(createUserRequest.getEmail())).thenReturn(Optional.empty());
        when(userMapper.insert(any(User.class))).thenReturn(1);

        // Act
        User result = userService.createUser(createUserRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo(createUserRequest.getUsername());
        assertThat(result.getEmail()).isEqualTo(createUserRequest.getEmail());
        assertThat(result.getFullName()).isEqualTo(createUserRequest.getFullName());
        assertThat(result.getAge()).isEqualTo(createUserRequest.getAge());
        
        verify(userMapper).findByUsername(createUserRequest.getUsername());
        verify(userMapper).findByEmail(createUserRequest.getEmail());
        verify(userMapper).insert(any(User.class));
    }

    @Test
    @DisplayName("创建用户 - 用户名已存在")
    void createUser_UsernameExists_ThrowsException() {
        // Arrange
        when(userMapper.findByUsername(createUserRequest.getUsername())).thenReturn(Optional.of(testUser));

        // Act & Assert
        assertThatThrownBy(() -> userService.createUser(createUserRequest))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("用户名已存在");
        
        verify(userMapper).findByUsername(createUserRequest.getUsername());
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    @DisplayName("创建用户 - 邮箱已存在")
    void createUser_EmailExists_ThrowsException() {
        // Arrange
        when(userMapper.findByUsername(createUserRequest.getUsername())).thenReturn(Optional.empty());
        when(userMapper.findByEmail(createUserRequest.getEmail())).thenReturn(Optional.of(testUser));

        // Act & Assert
        assertThatThrownBy(() -> userService.createUser(createUserRequest))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("邮箱已存在");
        
        verify(userMapper).findByUsername(createUserRequest.getUsername());
        verify(userMapper).findByEmail(createUserRequest.getEmail());
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    @DisplayName("根据ID获取用户 - 成功")
    void getUserById_Success() {
        // Arrange
        Long userId = 1L;
        when(userMapper.findById(userId)).thenReturn(Optional.of(testUser));

        // Act
        User result = userService.getUserById(userId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(userId);
        verify(userMapper).findById(userId);
    }

    @Test
    @DisplayName("根据ID获取用户 - 用户不存在")
    void getUserById_NotFound_ThrowsException() {
        // Arrange
        Long userId = 999L;
        when(userMapper.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.getUserById(userId))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("用户未找到");
        
        verify(userMapper).findById(userId);
    }

    @Test
    @DisplayName("根据用户名获取用户 - 成功")
    void getUserByUsername_Success() {
        // Arrange
        String username = "testuser";
        when(userMapper.findByUsername(username)).thenReturn(Optional.of(testUser));

        // Act
        Optional<User> result = userService.getUserByUsername(username);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo(username);
        verify(userMapper).findByUsername(username);
    }

    @Test
    @DisplayName("获取所有用户 - 成功")
    void getAllUsers_Success() {
        // Arrange
        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("user2");
        List<User> users = Arrays.asList(testUser, user2);
        when(userMapper.findAll()).thenReturn(users);

        // Act
        List<User> result = userService.getAllUsers();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(testUser, user2);
        verify(userMapper).findAll();
    }

    @Test
    @DisplayName("分页获取用户 - 成功")
    void getUsersWithPagination_Success() {
        // Arrange
        int page = 0;
        int size = 10;
        List<User> users = Arrays.asList(testUser);
        when(userMapper.findAllWithPagination(0, 10)).thenReturn(users);

        // Act
        List<User> result = userService.getUsersWithPagination(page, size);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(testUser);
        verify(userMapper).findAllWithPagination(0, 10);
    }

    @Test
    @DisplayName("获取用户总数 - 成功")
    void getUserCount_Success() {
        // Arrange
        long expectedCount = 5L;
        when(userMapper.count()).thenReturn(expectedCount);

        // Act
        long result = userService.getUserCount();

        // Assert
        assertThat(result).isEqualTo(expectedCount);
        verify(userMapper).count();
    }

    @Test
    @DisplayName("更新用户 - 成功")
    void updateUser_Success() {
        // Arrange
        Long userId = 1L;
        when(userMapper.findById(userId)).thenReturn(Optional.of(testUser));
        when(userMapper.existsByUsernameAndNotId(updateUserRequest.getUsername(), userId)).thenReturn(false);
        when(userMapper.existsByEmailAndNotId(updateUserRequest.getEmail(), userId)).thenReturn(false);
        when(userMapper.update(any(User.class))).thenReturn(1);

        // Act
        User result = userService.updateUser(userId, updateUserRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo(updateUserRequest.getUsername());
        assertThat(result.getEmail()).isEqualTo(updateUserRequest.getEmail());
        assertThat(result.getFullName()).isEqualTo(updateUserRequest.getFullName());
        assertThat(result.getAge()).isEqualTo(updateUserRequest.getAge());
        
        verify(userMapper).findById(userId);
        verify(userMapper).existsByUsernameAndNotId(updateUserRequest.getUsername(), userId);
        verify(userMapper).existsByEmailAndNotId(updateUserRequest.getEmail(), userId);
        verify(userMapper).update(any(User.class));
    }

    @Test
    @DisplayName("更新用户 - 用户不存在")
    void updateUser_UserNotFound_ThrowsException() {
        // Arrange
        Long userId = 999L;
        when(userMapper.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.updateUser(userId, updateUserRequest))
                .isInstanceOf(UserNotFoundException.class);
        
        verify(userMapper).findById(userId);
        verify(userMapper, never()).update(any(User.class));
    }

    @Test
    @DisplayName("更新用户 - 用户名冲突")
    void updateUser_UsernameConflict_ThrowsException() {
        // Arrange
        Long userId = 1L;
        when(userMapper.findById(userId)).thenReturn(Optional.of(testUser));
        when(userMapper.existsByUsernameAndNotId(updateUserRequest.getUsername(), userId)).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> userService.updateUser(userId, updateUserRequest))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("用户名已存在");
        
        verify(userMapper).findById(userId);
        verify(userMapper).existsByUsernameAndNotId(updateUserRequest.getUsername(), userId);
        verify(userMapper, never()).update(any(User.class));
    }

    @Test
    @DisplayName("删除用户 - 成功")
    void deleteUser_Success() {
        // Arrange
        Long userId = 1L;
        when(userMapper.findById(userId)).thenReturn(Optional.of(testUser));
        when(userMapper.deleteById(userId)).thenReturn(1);

        // Act
        userService.deleteUser(userId);

        // Assert
        verify(userMapper).findById(userId);
        verify(userMapper).deleteById(userId);
    }

    @Test
    @DisplayName("删除用户 - 用户不存在")
    void deleteUser_UserNotFound_ThrowsException() {
        // Arrange
        Long userId = 999L;
        when(userMapper.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.deleteUser(userId))
                .isInstanceOf(UserNotFoundException.class);
        
        verify(userMapper).findById(userId);
        verify(userMapper, never()).deleteById(userId);
    }

    @Test
    @DisplayName("检查用户是否存在 - 存在")
    void userExists_True() {
        // Arrange
        Long userId = 1L;
        when(userMapper.findById(userId)).thenReturn(Optional.of(testUser));

        // Act
        boolean result = userService.userExists(userId);

        // Assert
        assertThat(result).isTrue();
        verify(userMapper).findById(userId);
    }

    @Test
    @DisplayName("检查用户是否存在 - 不存在")
    void userExists_False() {
        // Arrange
        Long userId = 999L;
        when(userMapper.findById(userId)).thenReturn(Optional.empty());

        // Act
        boolean result = userService.userExists(userId);

        // Assert
        assertThat(result).isFalse();
        verify(userMapper).findById(userId);
    }
}