package com.example.backend.service;

import com.example.backend.entity.Role;

import java.util.List;

public interface RoleService {
    Role createRole(String name, String description);
    
    void initializeRoles(List<Role> roles);
    
    long count();
    
    Role findByName(String name);
    
    List<Role> findAll();
}
