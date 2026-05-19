# 智慧养老陪伴服务平台

## 项目简介

本项目是一个面向老年人的智慧养老陪伴服务平台，提供服务预约、健康管理、通知提醒等功能。

## 技术栈

### 后端技术
- **框架**: Spring Boot 4.0.5
- **语言**: Java 21
- **数据库**: MySQL 8.0+
- **缓存**: Redis
- **认证**: JWT
- **API文档**: SpringDoc OpenAPI

### 前端技术
- **框架**: Vue 3 + Vite
- **状态管理**: Pinia
- **路由**: Vue Router
- **UI组件**: 原生Vue组件
- **图表**: ECharts
- **HTTP客户端**: Axios

## 项目结构

```
├── backend/           # 后端Spring Boot项目
│   ├── src/main/java/com/example/backend/
│   │   ├── controller/     # REST API控制器
│   │   ├── service/        # 业务逻辑层
│   │   ├── repository/     # 数据访问层
│   │   ├── entity/         # 实体类
│   │   ├── dto/            # 数据传输对象
│   │   ├── config/         # 配置类
│   │   ├── filter/         # 过滤器
│   │   ├── exception/      # 异常处理
│   │   ├── initializer/    # 数据初始化
│   │   └── util/           # 工具类
│   ├── src/main/resources/
│   │   ├── application*.properties  # 配置文件
│   │   └── db/             # 数据库初始化脚本
│   └── pom.xml             # Maven配置
├── frontend/          # 前端Vue项目
│   ├── src/
│   │   ├── views/          # 页面视图
│   │   ├── components/     # 公共组件
│   │   ├── router/         # 路由配置
│   │   ├── store/          # 状态管理
│   │   └── utils/          # 工具函数
│   ├── public/             # 静态资源
│   └── package.json        # npm配置
└── .gitignore         # Git忽略规则
```

## 快速开始

### 环境要求
- JDK 21+
- Node.js 18+
- MySQL 8.0+
- Redis 7.0+

### 后端启动

1. 创建数据库
```sql
CREATE DATABASE accompany_oldster CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 修改配置文件 `backend/src/main/resources/application-dev.properties`
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/accompany_oldster
spring.datasource.username=your_username
spring.datasource.password=your_password
```

3. 启动后端服务
```bash
cd backend
mvn spring-boot:run
```

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

### 访问地址
- 前端: http://localhost:5173
- 后端API: http://localhost:8080
- API文档: http://localhost:8080/swagger-ui.html

## 功能模块

| 模块 | 描述 |
|------|------|
| 用户管理 | 用户注册、登录、个人信息管理 |
| 服务管理 | 服务类型、服务列表管理 |
| 订单管理 | 服务预约、订单状态跟踪 |
| 健康管理 | 健康档案、体检记录 |
| 评价管理 | 服务评价、评分 |
| 反馈管理 | 用户反馈、意见收集 |
| 通知管理 | 系统通知、消息提醒 |
| 统计管理 | 数据统计、报表展示 |

## 项目初始化数据

开发环境启动时会自动初始化以下测试数据：
- 角色数据：系统管理员、普通用户等
- 服务类型：生活照料、健康护理、康复理疗等
- 测试用户：系统管理员、老年人用户、陪护人员

## 开发说明

### 代码规范
- 后端：遵循阿里巴巴Java开发规范
- 前端：使用ESLint + Prettier进行代码检查

### 分支策略
- `main` - 主分支，稳定版本
- `develop` - 开发分支
- `feature/*` - 功能特性分支

## 许可证

MIT License