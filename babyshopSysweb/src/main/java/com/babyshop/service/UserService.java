package com.babyshop.service;

import com.babyshop.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    
    Optional<User> findById(Long id);
    
    Optional<User> findByUsername(String username);
    
    List<User> findAll();
    
    User save(User user);
    
    void deleteById(Long id);
    
    boolean existsByUsername(String username);
    
    User createUser(User user);
    
    User updateUser(Long id, User user);
    
    boolean changePassword(Long id, String oldPassword, String newPassword);
    
    void updateLastLoginTime(Long id);
}
