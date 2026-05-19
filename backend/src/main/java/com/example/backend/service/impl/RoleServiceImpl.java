package com.example.backend.service.impl;

import com.example.backend.entity.Role;
import com.example.backend.repository.RoleRepository;
import com.example.backend.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Autowired
    public RoleServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public Role createRole(String name, String description) {
        if (roleRepository.findByName(name) != null) {
            throw new RuntimeException("角色已存在: " + name);
        }
        Role role = new Role();
        role.setName(name);
        role.setDescription(description);
        return roleRepository.save(role);
    }

    @Override
    public void initializeRoles(List<Role> roles) {
        for (Role role : roles) {
            if (roleRepository.findByName(role.getName()) == null) {
                roleRepository.save(role);
            }
        }
    }

    @Override
    public long count() {
        return roleRepository.count();
    }

    @Override
    public Role findByName(String name) {
        return roleRepository.findByName(name);
    }

    @Override
    public List<Role> findAll() {
        return roleRepository.findAll();
    }
}
