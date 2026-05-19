# 一键启动指南

## 前置要求

确保已安装 Docker 和 Docker Compose：
- Docker: https://www.docker.com/get-started
- Docker Compose: 通常随 Docker 一起安装

## 快速启动

### 方式一：使用默认配置启动

```bash
cd c:\MyCode\accompany_oldster
docker-compose up -d
```

### 方式二：自定义环境变量启动

1. 复制环境变量模板：
```bash
cp .env.example .env
```

2. 编辑 `.env` 文件，根据需要修改配置：
```env
DB_NAME=accompany_oldster
DB_USERNAME=admin
DB_PASSWORD=your-password
JWT_SECRET_KEY=your-secret-key
```

3. 启动服务：
```bash
docker-compose --env-file .env up -d
```

## 访问地址

| 服务 | 地址 |
|------|------|
| 前端页面 | http://localhost |
| 后端 API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui |
| MySQL | localhost:3306 |
| Redis | localhost:6379 |

## 测试账号

系统启动后会自动创建测试用户：

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 系统管理员 | sysadmin | 123456 |
| 管理员 | admin | 123456 |
| 陪护人员 | companion1 | 123456 |
| 老人 | elderly1 | 123456 |

## 服务管理

```bash
# 查看服务状态
docker-compose ps

# 查看服务日志
docker-compose logs -f

# 停止服务
docker-compose down

# 停止服务并删除数据卷（谨慎使用）
docker-compose down -v

# 重新构建并启动
docker-compose up -d --build
```

## 项目结构

```
├── docker-compose.yml      # Docker Compose 配置
├── .env.example           # 环境变量模板
├── backend/
│   └── Dockerfile         # 后端 Docker 配置
└── frontend/
    ├── Dockerfile         # 前端 Docker 配置
    └── nginx.conf         # Nginx 配置
```

## 注意事项

1. **首次启动**：首次启动时 MySQL 需要初始化数据库，可能需要等待 1-2 分钟
2. **端口占用**：确保 80、8080、3306、6379 端口未被占用
3. **数据持久化**：MySQL 和 Redis 数据会持久化到 Docker 卷中，重启容器不会丢失数据
4. **生产环境**：生产环境部署时请修改 JWT_SECRET_KEY 和 DB_PASSWORD 为安全值
5. **网络配置**：所有服务都在同一个自定义网络中，可以通过服务名互相访问