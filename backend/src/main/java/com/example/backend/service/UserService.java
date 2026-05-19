package com.example.backend.service;

import com.example.backend.entity.User;

import java.util.List;

public interface UserService {
    User createUser(User user);
    
    void initializeUsers(List<User> users);
    
    long count();
    
    User findByUsername(String username);
    
    List<User> findAll();
}
