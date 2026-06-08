package com.example.usermanagement.mapper;

import com.example.usermanagement.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * UserMapper 数据访问层测试
 * 使用@MybatisTest只加载MyBatis相关组件和内存数据库
 */
@MybatisTest
@ActiveProfiles("test")
@DisplayName("UserMapper 数据访问层测试")
class UserMapperTest {

    @Autowired
    private UserMapper userMapper;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setFullName("Test User");
        testUser.setAge(25);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("插入用户 - 成功")
    void insert_Success() {
        // Act
        int result = userMapper.insert(testUser);

        // Assert
        assertThat(result).isEqualTo(1);
        assertThat(testUser.getId()).isNotNull();
        assertThat(testUser.getId()).isGreaterThan(0);
    }

    @Test
    @DisplayName("根据ID查找用户 - 成功")
    void findById_Success() {
        // Arrange
        userMapper.insert(testUser);
        Long userId = testUser.getId();

        // Act
        Optional<User> result = userMapper.findById(userId);

        // Assert
        assertThat(result).isPresent();
        User foundUser = result.get();
        assertThat(foundUser.getId()).isEqualTo(userId);
        assertThat(foundUser.getUsername()).isEqualTo(testUser.getUsername());
        assertThat(foundUser.getEmail()).isEqualTo(testUser.getEmail());
        assertThat(foundUser.getFullName()).isEqualTo(testUser.getFullName());
        assertThat(foundUser.getAge()).isEqualTo(testUser.getAge());
    }

    @Test
    @DisplayName("根据ID查找用户 - 用户不存在")
    void findById_NotFound() {
        // Act
        Optional<User> result = userMapper.findById(999L);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("根据用户名查找用户 - 成功")
    void findByUsername_Success() {
        // Arrange
        userMapper.insert(testUser);

        // Act
        Optional<User> result = userMapper.findByUsername(testUser.getUsername());

        // Assert
        assertThat(result).isPresent();
        User foundUser = result.get();
        assertThat(foundUser.getUsername()).isEqualTo(testUser.getUsername());
        assertThat(foundUser.getEmail()).isEqualTo(testUser.getEmail());
    }

    @Test
    @DisplayName("根据用户名查找用户 - 用户不存在")
    void findByUsername_NotFound() {
        // Act
        Optional<User> result = userMapper.findByUsername("nonexistent");

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("根据邮箱查找用户 - 成功")
    void findByEmail_Success() {
        // Arrange
        userMapper.insert(testUser);

        // Act
        Optional<User> result = userMapper.findByEmail(testUser.getEmail());

        // Assert
        assertThat(result).isPresent();
        User foundUser = result.get();
        assertThat(foundUser.getEmail()).isEqualTo(testUser.getEmail());
        assertThat(foundUser.getUsername()).isEqualTo(testUser.getUsername());
    }

    @Test
    @DisplayName("根据邮箱查找用户 - 用户不存在")
    void findByEmail_NotFound() {
        // Act
        Optional<User> result = userMapper.findByEmail("nonexistent@example.com");

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("查找所有用户 - 成功")
    void findAll_Success() {
        // Arrange
        User user2 = new User();
        user2.setUsername("user2");
        user2.setEmail("user2@example.com");
        user2.setFullName("User Two");
        user2.setAge(30);

        userMapper.insert(testUser);
        userMapper.insert(user2);

        // Act
        List<User> result = userMapper.findAll();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).extracting(User::getUsername)
                .containsExactlyInAnyOrder("testuser", "user2");
    }

    @Test
    @DisplayName("查找所有用户 - 空列表")
    void findAll_EmptyList() {
        // Act
        List<User> result = userMapper.findAll();

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("分页查找用户 - 成功")
    void findAllWithPagination_Success() {
        // Arrange
        User user2 = new User();
        user2.setUsername("user2");
        user2.setEmail("user2@example.com");
        user2.setFullName("User Two");
        user2.setAge(30);

        User user3 = new User();
        user3.setUsername("user3");
        user3.setEmail("user3@example.com");
        user3.setFullName("User Three");
        user3.setAge(35);

        userMapper.insert(testUser);
        userMapper.insert(user2);
        userMapper.insert(user3);

        // Act
        List<User> result = userMapper.findAllWithPagination(0, 2);

        // Assert
        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("获取用户总数 - 成功")
    void count_Success() {
        // Arrange
        User user2 = new User();
        user2.setUsername("user2");
        user2.setEmail("user2@example.com");
        user2.setFullName("User Two");
        user2.setAge(30);

        userMapper.insert(testUser);
        userMapper.insert(user2);

        // Act
        long result = userMapper.count();

        // Assert
        assertThat(result).isEqualTo(2);
    }

    @Test
    @DisplayName("获取用户总数 - 空表")
    void count_EmptyTable() {
        // Act
        long result = userMapper.count();

        // Assert
        assertThat(result).isEqualTo(0);
    }

    @Test
    @DisplayName("更新用户 - 成功")
    void update_Success() {
        // Arrange
        userMapper.insert(testUser);
        testUser.setUsername("updateduser");
        testUser.setEmail("updated@example.com");
        testUser.setFullName("Updated User");
        testUser.setAge(30);

        // Act
        int result = userMapper.update(testUser);

        // Assert
        assertThat(result).isEqualTo(1);
        
        Optional<User> updatedUser = userMapper.findById(testUser.getId());
        assertThat(updatedUser).isPresent();
        assertThat(updatedUser.get().getUsername()).isEqualTo("updateduser");
        assertThat(updatedUser.get().getEmail()).isEqualTo("updated@example.com");
        assertThat(updatedUser.get().getFullName()).isEqualTo("Updated User");
        assertThat(updatedUser.get().getAge()).isEqualTo(30);
    }

    @Test
    @DisplayName("更新用户 - 部分字段更新")
    void update_PartialFields() {
        // Arrange
        userMapper.insert(testUser);
        String originalEmail = testUser.getEmail();
        String originalFullName = testUser.getFullName();
        
        // 只更新用户名和年龄
        testUser.setUsername("newusername");
        testUser.setAge(35);
        testUser.setEmail(null); // 不更新邮箱
        testUser.setFullName(null); // 不更新姓名

        // Act
        int result = userMapper.update(testUser);

        // Assert
        assertThat(result).isEqualTo(1);
        
        Optional<User> updatedUser = userMapper.findById(testUser.getId());
        assertThat(updatedUser).isPresent();
        assertThat(updatedUser.get().getUsername()).isEqualTo("newusername");
        assertThat(updatedUser.get().getAge()).isEqualTo(35);
        assertThat(updatedUser.get().getEmail()).isEqualTo(originalEmail);
        assertThat(updatedUser.get().getFullName()).isEqualTo(originalFullName);
    }

    @Test
    @DisplayName("根据ID删除用户 - 成功")
    void deleteById_Success() {
        // Arrange
        userMapper.insert(testUser);
        Long userId = testUser.getId();

        // Act
        int result = userMapper.deleteById(userId);

        // Assert
        assertThat(result).isEqualTo(1);
        
        Optional<User> deletedUser = userMapper.findById(userId);
        assertThat(deletedUser).isEmpty();
    }

    @Test
    @DisplayName("根据ID删除用户 - 用户不存在")
    void deleteById_NotFound() {
        // Act
        int result = userMapper.deleteById(999L);

        // Assert
        assertThat(result).isEqualTo(0);
    }

    @Test
    @DisplayName("检查用户名是否存在（排除指定ID） - 存在")
    void existsByUsernameAndNotId_Exists() {
        // Arrange
        userMapper.insert(testUser);
        
        User user2 = new User();
        user2.setUsername("user2");
        user2.setEmail("user2@example.com");
        user2.setFullName("User Two");
        user2.setAge(30);
        userMapper.insert(user2);

        // Act
        boolean result = userMapper.existsByUsernameAndNotId("user2", testUser.getId());

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("检查用户名是否存在（排除指定ID） - 不存在")
    void existsByUsernameAndNotId_NotExists() {
        // Arrange
        userMapper.insert(testUser);

        // Act
        boolean result = userMapper.existsByUsernameAndNotId("nonexistent", testUser.getId());

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("检查用户名是否存在（排除指定ID） - 是同一用户")
    void existsByUsernameAndNotId_SameUser() {
        // Arrange
        userMapper.insert(testUser);

        // Act
        boolean result = userMapper.existsByUsernameAndNotId(testUser.getUsername(), testUser.getId());

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("检查邮箱是否存在（排除指定ID） - 存在")
    void existsByEmailAndNotId_Exists() {
        // Arrange
        userMapper.insert(testUser);
        
        User user2 = new User();
        user2.setUsername("user2");
        user2.setEmail("user2@example.com");
        user2.setFullName("User Two");
        user2.setAge(30);
        userMapper.insert(user2);

        // Act
        boolean result = userMapper.existsByEmailAndNotId("user2@example.com", testUser.getId());

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("检查邮箱是否存在（排除指定ID） - 不存在")
    void existsByEmailAndNotId_NotExists() {
        // Arrange
        userMapper.insert(testUser);

        // Act
        boolean result = userMapper.existsByEmailAndNotId("nonexistent@example.com", testUser.getId());

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("检查邮箱是否存在（排除指定ID） - 是同一用户")
    void existsByEmailAndNotId_SameUser() {
        // Arrange
        userMapper.insert(testUser);

        // Act
        boolean result = userMapper.existsByEmailAndNotId(testUser.getEmail(), testUser.getId());

        // Assert
        assertThat(result).isFalse();
    }
}