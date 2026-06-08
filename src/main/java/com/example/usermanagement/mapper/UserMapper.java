package com.example.usermanagement.mapper;

import com.example.usermanagement.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {
    
    /**
     * 插入用户
     */
    int insert(User user);
    
    /**
     * 根据ID查找用户
     */
    Optional<User> findById(@Param("id") Long id);
    
    /**
     * 根据用户名查找用户
     */
    Optional<User> findByUsername(@Param("username") String username);
    
    /**
     * 根据邮箱查找用户
     */
    Optional<User> findByEmail(@Param("email") String email);
    
    /**
     * 查找所有用户
     */
    List<User> findAll();
    
    /**
     * 分页查找用户
     */
    List<User> findAllWithPagination(@Param("offset") int offset, @Param("limit") int limit);
    
    /**
     * 获取用户总数
     */
    long count();
    
    /**
     * 更新用户
     */
    int update(User user);
    
    /**
     * 根据ID删除用户
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 检查用户名是否存在（排除指定ID）
     */
    boolean existsByUsernameAndNotId(@Param("username") String username, @Param("id") Long id);
    
    /**
     * 检查邮箱是否存在（排除指定ID）
     */
    boolean existsByEmailAndNotId(@Param("email") String email, @Param("id") Long id);
}