# 学生信息管理系统

基于 Spring Boot + Vue 3 的学生信息管理系统

## 技术栈

### 后端
- Spring Boot 3.2.0
- Spring Security + JWT 认证
- MyBatis-Plus
- MySQL

### 前端
- Vue 3
- Element Plus
- Axios
- Vite

## 功能特性

- ✅ 用户登录注册
- ✅ JWT  token 认证
- ✅ 超级用户/普通用户角色切换
- ✅ 学生信息分页查询
- ✅ 学生信息增删改查（CRUD）
- ✅ 批量删除（仅超级用户）
- ✅ 搜索功能

## 项目结构

```
student-management/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/com/example/student/
│   │   ├── controller/      # 控制器
│   │   ├── service/         # 业务逻辑
│   │   ├── repository/      # 数据访问
│   │   ├── entity/          # 实体类
│   │   ├── dto/             # 数据传输对象
│   │   ├── config/          # 配置类
│   │   └── security/        # 安全配置
│   ├── src/main/resources/
│   │   └── application.yml  # 配置文件
│   ├── sql/
│   │   └── init.sql         # 数据库初始化脚本
│   └── pom.xml
│
└── frontend/                # Vue 3 前端
    ├── src/
    │   ├── api/             # API 接口
    │   ├── views/           # 页面组件
    │   ├── router/          # 路由配置
    │   ├── assets/          # 静态资源
    │   └── main.js          # 入口文件
    ├── package.json
    └── vite.config.js
```

## 快速开始

### 1. 数据库配置

```bash
# 创建数据库
mysql -u root -p < backend/sql/init.sql
```

修改 `backend/src/main/resources/application.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/student_db
    username: root
    password: your_password
```

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端启动在 http://localhost:8080

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端启动在 http://localhost:3000

## 角色说明

| 角色 | 说明 | 权限 |
|------|------|------|
| ADMIN | 超级用户 | 增删改查、批量删除、角色切换 |
| USER | 普通用户 | 增删改查（无删除权限） |

## API 接口

### 认证接口
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/switch-role` - 角色切换
- `GET /api/auth/me` - 获取当前用户信息

### 学生接口
- `GET /api/students` - 分页查询学生
- `GET /api/students/{id}` - 获取学生详情
- `POST /api/students` - 添加学生
- `PUT /api/students/{id}` - 更新学生
- `DELETE /api/students/{id}` - 删除学生（仅超级用户）
- `DELETE /api/students/batch` - 批量删除（仅超级用户）

## 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 超级用户 |
| user1 | 123456 | 普通用户 |

（实际密码为 bcrypt 加密，首次建议通过注册页面创建新用户）