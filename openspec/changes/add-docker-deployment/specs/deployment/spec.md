## ADDED Requirements

### Requirement: 前端Docker镜像构建
系统MUST提供前端Docker镜像，将Vue3应用打包为nginx静态文件服务。

#### Scenario: 前端镜像构建成功
- **WHEN** 执行 `docker build -t yunluoxincheng/easymall-frontend:latest ./mall-frontend`
- **THEN** 生成包含Vue应用构建产物的nginx镜像
- **AND** 镜像体积小于100MB
- **AND** 暴露80端口
- **AND** 包含nginx配置文件支持SPA路由

#### Scenario: 前端容器运行
- **WHEN** 启动前端容器
- **THEN** nginx正确服务静态文件
- **AND** API请求代理到后端容器
- **AND** 支持Hash模式路由

### Requirement: 后端Docker镜像构建
系统MUST提供后端Docker镜像，打包Spring Boot应用为可执行容器。

#### Scenario: 后端镜像构建成功
- **WHEN** 执行 `docker build -t yunluoxincheng/easymall-backend:latest ./mall-backend`
- **THEN** 生成包含jar文件的可运行镜像
- **AND** 镜像基于OpenJDK 17 JRE
- **AND** 暴露8080端口
- **AND** 支持环境变量配置

#### Scenario: 后端容器连接数据库
- **WHEN** 后端容器启动时配置了正确的数据库环境变量
- **THEN** 应用成功连接到MySQL容器
- **AND** Flyway自动执行数据库迁移
- **AND** 应用正常响应API请求

#### Scenario: 环境变量配置
- **WHEN** 设置环境变量 `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
- **THEN** 后端应用使用这些变量连接数据库
- **AND** JWT_SECRET通过环境变量传入
- **AND** FILE_UPLOAD_BASE_URL通过环境变量配置

### Requirement: MySQL Docker镜像构建
系统MUST提供MySQL Docker镜像，预配置项目所需的数据库和用户。

#### Scenario: MySQL镜像构建成功
- **WHEN** 执行 `docker build -t yunluoxincheng/easymall-mysql:latest ./docker/mysql`
- **THEN** 生成基于MySQL 8.4的镜像
- **AND** 包含初始化脚本创建easymall数据库
- **AND** 创建专用数据库用户
- **AND** 暴露3306端口

#### Scenario: MySQL容器初始化
- **WHEN** MySQL容器首次启动
- **THEN** 自动创建easymall数据库
- **AND** 创建专用用户并授权
- **AND** 数据持久化到挂载的volume

### Requirement: Docker Hub镜像发布
系统MUST支持将构建的镜像发布到Docker Hub。

#### Scenario: 推送镜像到Docker Hub
- **WHEN** 执行docker push命令
- **THEN** 镜像成功上传到yunluoxincheng的Docker Hub
- **AND** 包含frontend、backend、mysql三个镜像
- **AND** 支持版本标签（如v1.0.0）

### Requirement: 云服务器部署文档
系统MUST提供详细的云服务器部署文档，使用纯docker命令。

#### Scenario: 按照文档部署成功
- **WHEN** 按照部署文档执行步骤
- **THEN** 能够在只有docker的云服务器上部署完整系统
- **AND** 所有容器正常运行
- **AND** 前端可以通过浏览器访问
- **AND** 后端API正常响应

#### Scenario: 部署文档包含必需内容
- **GIVEN** 部署文档存在
- **THEN** 文档MUST包含镜像构建步骤
- **AND** 文档MUST包含Docker Hub推送步骤
- **AND** 文档MUST包含云服务器部署步骤
- **AND** 文档MUST包含网络和volume创建命令
- **AND** 文档MUST包含容器启动命令
- **AND** 文档MUST包含环境变量配置说明
- **AND** 文档MUST包含故障排查指南

### Requirement: 网络和存储配置
系统MUST配置Docker网络和持久化存储。

#### Scenario: 自定义网络创建
- **WHEN** 执行网络创建命令
- **THEN** 创建名为easymall-network的Docker网络
- **AND** 所有容器连接到该网络
- **AND** 容器可以通过容器名互相访问

#### Scenario: 数据持久化
- **WHEN** MySQL容器配置了volume挂载
- **THEN** 数据库数据持久化到宿主机
- **AND** 容器删除后数据不丢失
- **AND** 后端上传文件持久化到宿主机

### Requirement: 本地开发环境支持
系统MUST支持使用Docker Compose快速启动本地开发环境（可选）。

#### Scenario: Docker Compose启动
- **WHEN** 执行 `docker-compose up`
- **THEN** 同时启动前端、后端、MySQL容器
- **AND** 容器间网络正确配置
- **AND** 可以通过localhost访问前端

### Requirement: 部署验证
系统MUST提供验证部署成功的方法。

#### Scenario: 部署成功验证
- **GIVEN** 所有容器已启动
- **WHEN** 执行验证命令
- **THEN** 所有容器状态为healthy
- **AND** 前端页面可访问
- **AND** 后端健康检查端点返回成功
- **AND** 数据库连接正常
