package com.example.backend.initializer;

import com.example.backend.entity.Role;
import com.example.backend.service.RoleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(1)
@ConditionalOnProperty(name = "app.init.roles.enabled", havingValue = "true", matchIfMissing = true)
public class RoleDataInitializer implements DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(RoleDataInitializer.class);

    private final RoleService roleService;

    @Autowired
    public RoleDataInitializer(RoleService roleService) {
        this.roleService = roleService;
    }

    @Override
    public void initialize() {
        logger.info("开始初始化角色数据...");

        if (roleService.count() > 0) {
            logger.info("角色数据已存在，跳过初始化");
            return;
        }

        List<Role> roles = new ArrayList<>();

        Role elderlyUser = new Role();
        elderlyUser.setName("elderly_user");
        elderlyUser.setDescription("老年用户角色");
        roles.add(elderlyUser);

        Role companion = new Role();
        companion.setName("companion");
        companion.setDescription("提供陪诊服务的人员");
        roles.add(companion);

        Role communityAdmin = new Role();
        communityAdmin.setName("community_admin");
        communityAdmin.setDescription("社区管理角色");
        roles.add(communityAdmin);

        Role systemAdmin = new Role();
        systemAdmin.setName("system_admin");
        systemAdmin.setDescription("系统最高权限管理员，不可注册");
        roles.add(systemAdmin);

        roleService.initializeRoles(roles);
        logger.info("角色数据初始化完成！");
    }

    @Override
    public String getInitializerName() {
        return "RoleDataInitializer";
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
