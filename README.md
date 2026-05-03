# Emims - 实验室管理系统

一个基于Spring Boot 4.0.6和Vue 3的现代化实验室管理系统，提供完整的实验室管理、样品管理、质量控制等功能。

## 技术栈

### 后端技术
- **Spring Boot 4.0.6** - 核心框架
- **Java 21** - 开发语言
- **MyBatis-Plus 3.5.16** - ORM框架
- **MySQL** - 数据库
- **Spring Security** - 安全框架
- **JWT (jjwt 0.12.6)** - 身份认证
- **Knife4j 4.5.0** - API文档
- **Nacos 2.4.3** - 配置中心
- **Hutool 5.8.34** - 工具类库
- **Lombok** - 简化代码

### 前端技术
- **Vue 3.5.0** - 前端框架
- **Vite 6.0.0** - 构建工具
- **Element Plus 2.9.0** - UI组件库
- **Vue Router 4.4.0** - 路由管理
- **Pinia 2.2.0** - 状态管理
- **Axios 1.7.0** - HTTP客户端

## 功能模块

### 实验室管理
- 实验室质量控制
- 实验室报告管理
- 实验室测试结果

### 系统管理
- 用户管理
- 角色管理
- 菜单管理
- 字典管理

### 样品管理
- 样品信息管理
- 样品检测记录

### 基础数据
- 系统基础数据维护

## 项目结构

```
Emims/
├── src/
│   ├── main/
│   │   ├── java/com/xuhui/emims/
│   │   │   ├── config/          # 配置类
│   │   │   ├── common/          # 通用组件
│   │   │   ├── security/        # 安全相关
│   │   │   └── modules/         # 业务模块
│   │   │       ├── lab/         # 实验室管理
│   │   │       ├── sample/      # 样品管理
│   │   │       ├── system/      # 系统管理
│   │   │       └── base/        # 基础数据
│   │   └── resources/
│   └── test/
├── frontend/
│   ├── src/
│   │   ├── api/                # API接口
│   │   ├── views/              # 页面组件
│   │   ├── router/             # 路由配置
│   │   ├── store/              # 状态管理
│   │   └── utils/              # 工具函数
│   └── package.json
├── docker-compose.yml
├── Dockerfile
└── pom.xml
```

## 快速开始

### 环境要求
- JDK 21+
- Maven 3.6+
- Node.js 20+
- MySQL 8.0+
- Nacos 2.4.3+

### 后端启动

1. 克隆项目
```bash
git clone <repository-url>
cd Emims
```

2. 配置数据库
   - 创建MySQL数据库
   - 修改 `src/main/resources/application.yml` 中的数据库配置

3. 配置Nacos
   - 启动Nacos服务
   - 修改 `src/main/resources/application.yml` 中的Nacos配置

4. 启动后端
```bash
# 使用Maven
mvn spring-boot:run

# 或使用IDEA直接运行 EmimsApplication.java
```

5. 访问API文档
   - Knife4j文档地址: http://localhost:8080/doc.html

### 前端启动

1. 进入前端目录
```bash
cd frontend
```

2. 安装依赖
```bash
npm install
```

3. 启动开发服务器
```bash
npm run dev
```

4. 访问应用
   - 开发环境: http://localhost:5173

## Docker部署

### 使用Docker Compose

1. 配置环境变量
```bash
cp .env.example .env
# 编辑.env文件，设置Nacos用户名密码等
```

2. 启动服务
```bash
docker-compose up -d
```

3. 查看日志
```bash
docker-compose logs -f
```

4. 停止服务
```bash
docker-compose down
```

### 构建镜像

```bash
docker build -t emims:latest .
```

## API文档

系统使用Knife4j提供完整的API文档，访问地址：
- Knife4j文档: http://localhost:8080/doc.html

## 安全说明

- 系统使用JWT进行身份认证
- 所有API接口需要有效的JWT Token
- Token通过登录接口获取
- Token包含用户信息和权限信息

## 开发规范

- 后端遵循Spring Boot最佳实践
- 前端使用Vue 3 Composition API
- 代码格式化使用Prettier
- 提交代码前进行代码审查
