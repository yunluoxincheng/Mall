# Change: 添加Docker容器化部署支持

## Why

当前项目仅在本地开发环境运行，需要一套标准化的Docker容器化方案以便在云服务器上快速部署。Docker化后可以实现：
- 环境一致性：开发、测试、生产环境完全一致
- 快速部署：一键启动所有服务
- 易于维护：版本化的镜像管理
- 可扩展性：方便横向扩展

## What Changes

- **新增前端Docker镜像**：基于nginx的多阶段构建，将Vue3应用打包为静态文件并配置nginx服务
- **新增后端Docker镜像**：基于OpenJDK 17的Spring Boot应用镜像
- **新增MySQL Docker镜像**：包含项目所有Flyway迁移脚本的MySQL 8.4镜像
- **新增Docker Compose配置**：本地开发环境一键启动（可选）
- **新增部署文档**：详细的镜像构建和云服务器部署步骤，使用纯docker命令

**技术栈**：
- 前端：nginx:alpine + Vue 3静态文件
- 后端：OpenJDK 17 (eclipse-temurin:17-jre-alpine)
- 数据库：MySQL 8.4

## Impact

- **影响范围**：新增部署能力，不影响现有代码功能
- **Docker Hub发布**：镜像将发布到 `yunluoxincheng/easymall-*` 仓库
- **新增文件**：
  - `mall-frontend/Dockerfile`
  - `mall-frontend/nginx.conf`
  - `mall-backend/Dockerfile`
  - `docker/mysql/Dockerfile`
  - `docker-compose.yml`（可选，用于本地开发）
  - `docs/DOCKER_DEPLOYMENT.md`（部署文档）
- **环境变量**：后端需要配置数据库连接、Redis连接等环境变量
