# Docker化部署设计文档

## Context

EasyMall是一个全栈电商系统，包含：
- **前端**：Vue 3 + Vite + Element Plus，开发端口5173
- **后端**：Spring Boot 4.0.1 + Java 17，运行端口8080
- **数据库**：MySQL 8.4，使用Flyway管理数据库迁移
- **缓存**：Redis（当前使用localhost，需要配置为独立容器或外部服务）

**约束条件**：
- 云服务器只安装了Docker，需要使用纯docker命令部署
- Docker Hub用户名：`yunluoxincheng`
- 项目已有Flyway迁移脚本在 `mall-backend/src/main/resources/db/migration/`

## Goals / Non-Goals

**Goals**：
- 创建可独立运行的Docker镜像（前端、后端、MySQL）
- 提供完整的部署文档和步骤
- 支持通过环境变量配置敏感信息
- 镜像体积优化（多阶段构建、alpine基础镜像）

**Non-Goals**：
- 不包含Redis容器化（假设使用云服务器外部Redis或后续单独处理）
- 不包含Docker Swarm/Kubernetes编排
- 不包含CI/CD自动化流程

## Decisions

### 1. 前端镜像架构

**决策**：使用nginx:alpine作为基础镜像，多阶段构建

**理由**：
- nginx原生支持静态文件服务和SPA路由
- alpine镜像体积小（~5MB基础）
- 多阶段构建：构建阶段使用node镜像，运行阶段只保留构建产物

**镜像名称**：`yunluoxincheng/easymall-frontend`

**构建流程**：
```
Stage 1 (build): node:20-alpine
  - 安装依赖 (npm ci)
  - 构建静态文件 (npm run build)

Stage 2 (runtime): nginx:alpine
  - 复制构建产物到 /usr/share/nginx/html
  - 复制自定义nginx.conf
  - 暴露80端口
```

### 2. 后端镜像架构

**决策**：使用eclipse-temurin:17-jre-alpine作为基础镜像

**理由**：
- Eclipse Temurin是OpenJDK的官方发行版
- JRE镜像比JDK镜像体积小
- alpine版本进一步减小体积

**镜像名称**：`yunluoxincheng/easymall-backend`

**环境变量**：
- `SPRING_DATASOURCE_URL`：数据库连接URL
- `SPRING_DATASOURCE_USERNAME`：数据库用户名
- `SPRING_DATASOURCE_PASSWORD`：数据库密码
- `SPRING_DATA_REDIS_HOST`：Redis主机
- `SPRING_DATA_REDIS_PORT`：Redis端口
- `JWT_SECRET`：JWT密钥
- `FILE_UPLOAD_BASE_URL`：文件上传访问URL

**构建流程**：
```
FROM eclipse-temurin:17-jre-alpine
  - 复制jar文件到 /app目录
  - 设置工作目录
  - 暴露8080端口
  - 设置启动命令
```

### 3. MySQL镜像架构

**决策**：基于mysql:8.4官方镜像，添加初始化脚本

**理由**：
- 官方镜像维护良好
- 支持 `/docker-entrypoint-initdb.d/` 自动执行初始化脚本
- 数据持久化通过volume挂载

**镜像名称**：`yunluoxincheng/easymall-mysql`

**初始化策略**：
由于项目使用Flyway，有两个方案：

**方案A（推荐）**：MySQL镜像只创建数据库和用户，Flyway由后端应用执行
- 优点：遵循Flyway最佳实践，应用启动时自动迁移
- 缺点：无

**方案B**：MySQL镜像包含所有迁移脚本作为初始化脚本
- 优点：数据库启动后即包含所有表结构
- 缺点：绕过Flyway，失去版本管理优势

**采用方案A**：MySQL镜像只创建空的easymall数据库和专用用户。

### 4. 网络架构

**决策**：使用Docker自定义网络

**网络名称**：`easymall-network`

**网络配置**：
- 前端容器（80端口）-> 映射到宿主机80/443
- 后端容器（8080端口）-> 内部访问，不直接暴露
- MySQL容器（3306端口）-> 仅内部访问
- 所有容器在同一网络，通过容器名互相访问

**访问流程**：
```
用户 -> nginx(前端容器)
         -> proxy_pass http://backend:8080 (API请求)
```

## 风险评估

### 风险1：镜像体积过大
**缓解措施**：
- 使用alpine基础镜像
- 多阶段构建，只保留必要文件
- 清理构建缓存

### 风险2：环境配置泄露
**缓解措施**：
- 敏感信息通过环境变量传入
- 不在镜像中硬编码密码
- 部署文档明确说明环境变量设置

### 风险3：数据持久化
**缓解措施**：
- MySQL数据目录通过volume挂载到宿主机
- 后端上传文件目录通过volume挂载
- 部署文档说明备份策略

## 迁移计划

### 阶段1：本地构建测试
1. 编写Dockerfile
2. 本地构建镜像
3. 使用docker-compose测试

### 阶段2：推送到Docker Hub
1. 登录Docker Hub
2. 标记版本
3. 推送镜像

### 阶段3：云服务器部署
1. 拉取镜像
2. 创建网络和volume
3. 启动容器

### 回滚策略
- 保留旧版本镜像
- 使用版本标签管理（v1.0.0, v1.0.1）
- 可以快速切换到任意历史版本

## 容器资源规划

| 容器 | CPU限制 | 内存限制 | 磁盘挂载 |
|------|---------|----------|----------|
| frontend | 0.5 | 128MB | 无 |
| backend | 1.0 | 512MB | /data/easymall/uploads |
| mysql | 1.0 | 1GB | /var/lib/mysql |

## 端口映射

| 服务 | 容器内端口 | 宿主机端口 | 说明 |
|------|------------|------------|------|
| frontend | 80 | 80/443 | HTTP/HTTPS |
| backend | 8080 | - | 内部访问 |
| mysql | 3306 | - | 内部访问 |

## 开放问题

1. **Redis部署**：是否需要Redis的Docker化？
   - 当前方案假设使用外部Redis或单独部署
   - 可以在后续迭代中添加Redis容器

2. **HTTPS配置**：是否需要SSL证书？
   - 可以在nginx配置中添加SSL
   - 建议使用Let's Encrypt或购买证书

3. **日志管理**：容器日志如何收集？
   - 可以使用docker logs查看
   - 生产环境建议使用ELK或类似方案
