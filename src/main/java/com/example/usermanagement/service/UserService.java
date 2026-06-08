package com.example.usermanagement.service;

import com.example.usermanagement.dto.CreateUserRequest;
import com.example.usermanagement.dto.UpdateUserRequest;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.exception.UserAlreadyExistsException;
import com.example.usermanagement.exception.UserNotFoundException;
import com.example.usermanagement.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 用户服务类
 */
@Service
@Transactional
public class UserService {

    private final UserMapper userMapper;

    @Autowired
    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 创建用户
     */
    public User createUser(CreateUserRequest request) {
        // 检查用户名是否已存在
        if (userMapper.findByUsername(request.getUsername()).isPresent()) {
            throw new UserAlreadyExistsException("用户名已存在: " + request.getUsername());
        }

        // 检查邮箱是否已存在
        if (userMapper.findByEmail(request.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("邮箱已存在: " + request.getEmail());
        }

        // 创建新用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setAge(request.getAge());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.insert(user);
        return user;
    }

    /**
     * 根据ID获取用户
     */
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userMapper.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    /**
     * 根据用户名获取用户
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    /**
     * 获取所有用户
     */
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userMapper.findAll();
    }

    /**
     * 分页获取用户
     */
    @Transactional(readOnly = true)
    public List<User> getUsersWithPagination(int page, int size) {
        int offset = page * size;
        return userMapper.findAllWithPagination(offset, size);
    }

    /**
     * 获取用户总数
     */
    @Transactional(readOnly = true)
    public long getUserCount() {
        return userMapper.count();
    }

    /**
     * 更新用户
     */
    public User updateUser(Long id, UpdateUserRequest request) {
        // 检查用户是否存在
        User existingUser = getUserById(id);

        // 检查用户名是否与其他用户冲突
        if (request.getUsername() != null && 
            userMapper.existsByUsernameAndNotId(request.getUsername(), id)) {
            throw new UserAlreadyExistsException("用户名已存在: " + request.getUsername());
        }

        // 检查邮箱是否与其他用户冲突
        if (request.getEmail() != null && 
            userMapper.existsByEmailAndNotId(request.getEmail(), id)) {
            throw new UserAlreadyExistsException("邮箱已存在: " + request.getEmail());
        }

        // 更新用户信息
        if (request.getUsername() != null) {
            existingUser.setUsername(request.getUsername());
        }
        if (request.getEmail() != null) {
            existingUser.setEmail(request.getEmail());
        }
        if (request.getFullName() != null) {
            existingUser.setFullName(request.getFullName());
        }
        if (request.getAge() != null) {
            existingUser.setAge(request.getAge());
        }
        existingUser.setUpdatedAt(LocalDateTime.now());

        userMapper.update(existingUser);
        return existingUser;
    }

    /**
     * 删除用户
     */
    public void deleteUser(Long id) {
        // 检查用户是否存在
        getUserById(id);
        
        int deletedRows = userMapper.deleteById(id);
        if (deletedRows == 0) {
            throw new UserNotFoundException(id);
        }
    }

    /**
     * 检查用户是否存在
     */
    @Transactional(readOnly = true)
    public boolean userExists(Long id) {
        return userMapper.findById(id).isPresent();
    }
}