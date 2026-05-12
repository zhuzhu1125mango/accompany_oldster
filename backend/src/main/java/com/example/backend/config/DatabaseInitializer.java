package com.example.backend.config;

import com.example.backend.entity.*;
import com.example.backend.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final ServiceRepository serviceRepository;
    private final HospitalRepository hospitalRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.init.test-users-enabled:true}")
    private boolean testUsersEnabled;

    @Autowired
    public DatabaseInitializer(RoleRepository roleRepository, UserRepository userRepository,
                               ServiceTypeRepository serviceTypeRepository, ServiceRepository serviceRepository,
                               HospitalRepository hospitalRepository, OrderStatusRepository orderStatusRepository,
                               PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.serviceTypeRepository = serviceTypeRepository;
        this.serviceRepository = serviceRepository;
        this.hospitalRepository = hospitalRepository;
        this.orderStatusRepository = orderStatusRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("开始初始化数据库...");

        // 初始化角色
        initRoles();

        // 初始化订单状态
        initOrderStatuses();

        // 初始化服务类型
        initServiceTypes();

        // 初始化医院
        initHospitals();

        // 仅在配置启用且数据库为空时初始化测试用户
        if (testUsersEnabled && userRepository.count() == 0) {
            initTestUsers();
        } else if (!testUsersEnabled) {
            logger.info("测试用户初始化已禁用（配置: app.init.test-users-enabled=false）");
        } else {
            logger.info("用户表非空，跳过测试用户初始化");
        }

        // 无论用户是否已存在，只要服务表为空就初始化服务
        if (serviceRepository.count() == 0) {
            initServices();
        } else {
            logger.info("服务数据已存在，跳过服务初始化");
        }

        logger.info("数据库初始化完成！");
    }

    private void initRoles() {
        // 检查角色是否已存在
        if (roleRepository.count() == 0) {
            logger.info("正在初始化角色数据...");

            Role elderlyUser = new Role();
            elderlyUser.setName("elderly_user");
            elderlyUser.setDescription("老年用户角色");
            roleRepository.save(elderlyUser);

            Role companion = new Role();
            companion.setName("companion");
            companion.setDescription("提供陪诊服务的人员");
            roleRepository.save(companion);

            Role communityAdmin = new Role();
            communityAdmin.setName("community_admin");
            communityAdmin.setDescription("社区管理角色");
            roleRepository.save(communityAdmin);

            Role systemAdmin = new Role();
            systemAdmin.setName("system_admin");
            systemAdmin.setDescription("系统最高权限管理员，不可注册");
            roleRepository.save(systemAdmin);

            logger.info("角色数据初始化完成！");
        } else {
            logger.info("角色数据已存在，跳过初始化。");
        }
    }

    private void initTestUsers() {
        logger.info("正在初始化测试用户数据...");

        // 删除所有现有用户（确保角色关联正确）
        userRepository.deleteAll();

        // 获取角色
        Role systemAdminRole = roleRepository.findByName("system_admin");
        Role elderlyRole = roleRepository.findByName("elderly_user");
        Role companionRole = roleRepository.findByName("companion");
        Role communityRole = roleRepository.findByName("community_admin");

        // 创建系统管理员
        createTestUser("admin", "password123", "系统管理员", "13800138000",
                "sysadmin@example.com", "系统管理中心", 40, "男", systemAdminRole);

        // 创建老人用户
        createTestUser("elderly1", "password123", "张大爷", "13900139001",
                "elderly001@example.com", "幸福小区3号楼201室", 72, "男", elderlyRole);

        // 创建陪诊员
        createTestUser("companion1", "password123", "李护士", "13900139002",
                "companion001@example.com", "护理中心", 35, "女", companionRole);

        // 创建社区管理员
        createTestUser("community1", "password123", "王主任", "13900139003",
                "community001@example.com", "社区服务中心", 45, "男", communityRole);

        logger.info("测试用户数据初始化完成！");
    }

    private void createTestUser(String username, String password, String name, String phone,
                                  String email, String address, Integer age, String gender, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setName(name);
        user.setPhone(phone);
        user.setEmail(email);
        user.setAddress(address);
        user.setAge(age);
        user.setGender(gender);
        user.setStatus(1);

        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        userRepository.save(user);
    }
    
    private void initOrderStatuses() {
        if (orderStatusRepository.count() == 0) {
            logger.info("正在初始化订单状态数据...");
            
            OrderStatus pending = new OrderStatus();
            pending.setName("待确认");
            pending.setDescription("订单已创建，等待确认");
            orderStatusRepository.save(pending);
            
            OrderStatus confirmed = new OrderStatus();
            confirmed.setName("待服务");
            confirmed.setDescription("订单已确认，等待服务");
            orderStatusRepository.save(confirmed);
            
            OrderStatus inService = new OrderStatus();
            inService.setName("服务中");
            inService.setDescription("陪诊服务进行中");
            orderStatusRepository.save(inService);
            
            OrderStatus completed = new OrderStatus();
            completed.setName("已完成");
            completed.setDescription("陪诊服务已完成");
            orderStatusRepository.save(completed);
            
            OrderStatus cancelled = new OrderStatus();
            cancelled.setName("已取消");
            cancelled.setDescription("订单已取消");
            orderStatusRepository.save(cancelled);
            
            logger.info("订单状态数据初始化完成！");
        } else {
            logger.info("订单状态数据已存在，跳过初始化。");
        }
    }
    
    private void initServiceTypes() {
        if (serviceTypeRepository.count() == 0) {
            logger.info("正在初始化服务类型数据...");
            
            ServiceType regular = new ServiceType();
            regular.setName("常规陪诊");
            regular.setDescription("普通医院陪诊服务");
            serviceTypeRepository.save(regular);
            
            ServiceType specialist = new ServiceType();
            specialist.setName("专科陪诊");
            specialist.setDescription("特定专科陪诊服务");
            serviceTypeRepository.save(specialist);
            
            ServiceType emergency = new ServiceType();
            emergency.setName("急诊陪诊");
            emergency.setDescription("紧急情况下的陪诊服务");
            serviceTypeRepository.save(emergency);
            
            ServiceType longTerm = new ServiceType();
            longTerm.setName("长期护理");
            longTerm.setDescription("长期健康护理服务");
            serviceTypeRepository.save(longTerm);
            
            logger.info("服务类型数据初始化完成！");
        } else {
            logger.info("服务类型数据已存在，跳过初始化。");
        }
    }
    
    private void initHospitals() {
        if (hospitalRepository.count() == 0) {
            logger.info("正在初始化医院数据...");
            
            Hospital h1 = new Hospital();
            h1.setName("第一人民医院");
            h1.setAddress("市中心区健康路100号");
            h1.setLevel("三级甲等");
            h1.setPhone("010-12345678");
            hospitalRepository.save(h1);
            
            Hospital h2 = new Hospital();
            h2.setName("中医院");
            h2.setAddress("城东新区文化路88号");
            h2.setLevel("三级甲等");
            h2.setPhone("010-23456789");
            hospitalRepository.save(h2);
            
            Hospital h3 = new Hospital();
            h3.setName("妇幼保健院");
            h3.setAddress("城南区幸福大道66号");
            h3.setLevel("三级乙等");
            h3.setPhone("010-34567890");
            hospitalRepository.save(h3);
            
            Hospital h4 = new Hospital();
            h4.setName("康复医院");
            h4.setAddress("城西区建设街33号");
            h4.setLevel("二级甲等");
            h4.setPhone("010-45678901");
            hospitalRepository.save(h4);
            
            Hospital h5 = new Hospital();
            h5.setName("协和医院");
            h5.setAddress("城北区科技路99号");
            h5.setLevel("三级甲等");
            h5.setPhone("010-56789012");
            hospitalRepository.save(h5);
            
            logger.info("医院数据初始化完成！");
        } else {
            logger.info("医院数据已存在，跳过初始化。");
        }
    }
    
    private void initServices() {
        if (serviceRepository.count() == 0) {
            logger.info("正在初始化服务数据...");
            
            // 获取陪诊员和服务类型
            User companion = userRepository.findByUsername("companion1").orElse(null);
            ServiceType regularType = serviceTypeRepository.findByName("常规陪诊");
            ServiceType specialistType = serviceTypeRepository.findByName("专科陪诊");
            ServiceType emergencyType = serviceTypeRepository.findByName("急诊陪诊");
            ServiceType longTermType = serviceTypeRepository.findByName("长期护理");
            
            if (companion != null) {
                // 创建服务1
                ServiceEntity s1 = new ServiceEntity();
                s1.setServiceType(regularType);
                s1.setCompanion(companion);
                s1.setName("全程陪诊服务");
                s1.setDescription("提供医院就诊全程陪同服务，包括挂号、候诊、就诊、检查、取药等环节，专业陪诊员全程陪同，解决老人就医难题。");
                s1.setPrice(299.00);
                s1.setDuration(240);
                s1.setStatus(1);
                serviceRepository.save(s1);
                
                // 创建服务2
                ServiceEntity s2 = new ServiceEntity();
                s2.setServiceType(regularType);
                s2.setCompanion(companion);
                s2.setName("半日陪诊服务");
                s2.setDescription("半天时间的陪诊服务，适合简单门诊就医，包括挂号、就诊、取药等基础环节。");
                s2.setPrice(169.00);
                s2.setDuration(240);
                s2.setStatus(1);
                serviceRepository.save(s2);
                
                // 创建服务3
                ServiceEntity s3 = new ServiceEntity();
                s3.setServiceType(specialistType);
                s3.setCompanion(companion);
                s3.setName("专科陪诊-心内科");
                s3.setDescription("针对心血管疾病的专业陪诊服务，配备有相关科室经验的陪诊人员。");
                s3.setPrice(399.00);
                s3.setDuration(180);
                s3.setStatus(1);
                serviceRepository.save(s3);
                
                // 创建服务4
                ServiceEntity s4 = new ServiceEntity();
                s4.setServiceType(specialistType);
                s4.setCompanion(companion);
                s4.setName("专科陪诊-神经内科");
                s4.setDescription("针对神经系统疾病的专业陪诊服务。");
                s4.setPrice(399.00);
                s4.setDuration(180);
                s4.setStatus(1);
                serviceRepository.save(s4);
                
                // 创建服务5
                ServiceEntity s5 = new ServiceEntity();
                s5.setServiceType(emergencyType);
                s5.setCompanion(companion);
                s5.setName("急诊陪诊服务");
                s5.setDescription("24小时急诊陪诊服务，紧急情况下的快速响应陪诊。");
                s5.setPrice(599.00);
                s5.setDuration(120);
                s5.setStatus(1);
                serviceRepository.save(s5);
                
                // 创建服务6
                ServiceEntity s6 = new ServiceEntity();
                s6.setServiceType(longTermType);
                s6.setCompanion(companion);
                s6.setName("一周护理计划");
                s6.setDescription("连续7天的陪诊护理服务，适合术后恢复或长期治疗。");
                s6.setPrice(1999.00);
                s6.setDuration(10080);
                s6.setStatus(1);
                serviceRepository.save(s6);
                
                logger.info("服务数据初始化完成！共创建6条服务。");
            } else {
                logger.error("找不到陪诊员用户，无法初始化服务！");
            }
        } else {
            logger.info("服务数据已存在，跳过初始化。");
        }
    }
}
