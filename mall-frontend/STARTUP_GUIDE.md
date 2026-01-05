# 前端开发服务启动指南

## 📋 快速启动

### 方式一：使用启动脚本（推荐）

#### Windows CMD:
```batch
cd G:\Vue\Shopping\Shopping\vueShopping
start-dev.cmd
```

#### Windows PowerShell:
```powershell
cd G:\Vue\Shopping\Shopping\vueShopping
.\start-dev.ps1
```

#### macOS/Linux:
```bash
cd vueShopping
npm run dev
```

### 方式二：直接运行npm命令

```bash
npm run dev
```

## 🌐 访问地址

- **本地访问**: `http://127.0.0.1:5173/`
- **局域网访问**: `http://localhost:5173/` (需要同一网络)

## 🔧 系统要求

| 组件 | 要求 | 检查命令 |
|------|------|---------|
| Node.js | ≥20.19.0 或 ≥22.12.0 | `node --version` |
| npm | ≥10.0.0 | `npm --version` |
| Windows | 10或更新版本 | - |

## ⚙️ 配置说明

### Vite 配置 (vite.config.js)

#### 核心配置项:

1. **Hash模式路由插件** 
   - 自动处理所有非静态资源请求
   - 返回 index.html 以支持 Vue Router Hash 模式
   - 优先级：API → 静态资源 → 返回 index.html

2. **开发服务器**
   ```javascript
   server: {
     port: 5173,              // 监听端口
     host: '127.0.0.1',       // 仅本地访问（改为 0.0.0.0 允许局域网访问）
     open: false,             // 不自动打开浏览器
     middlewareMode: false,   // 完整服务器模式
     cors: true,              // 启用CORS
     watch: {
       usePolling: true,      // 使用轮询监听文件变化
       interval: 100          // 监听间隔100ms
     }
   }
   ```

3. **API代理** 
   ```javascript
   proxy: {
     '/api': {
       target: 'http://localhost:8080',  // 后端服务地址
       changeOrigin: true,                // 修改请求头中的origin
       rewrite: (path) => path           // 不重写路径
     }
   }
   ```

### 路由配置 (router/index.js)

- **路由模式**: Hash 模式 (`createWebHashHistory`)
- **优势**: 
  - 不依赖服务器端路由配置
  - URL 形如：`http://127.0.0.1:5173/#/page`
  - 页面刷新时不会产生404错误

## 🚀 常见问题解决

### 1. 服务无法启动

**症状**: `npm run dev` 卡住或报错

**解决步骤**:
```bash
# 1. 清理缓存
rm -rf node_modules
rm package-lock.json

# 2. 重新安装依赖
npm install

# 3. 重新启动
npm run dev
```

### 2. 无法访问 http://127.0.0.1:5173/

**症状**: 浏览器显示无法连接

**解决步骤**:
```bash
# 1. 检查Node进程
Get-Process node -ErrorAction SilentlyContinue

# 2. 强制停止旧进程
Get-Process node | Stop-Process -Force

# 3. 重新启动服务
npm run dev
```

### 3. 页面显示空白或404

**症状**: 页面空白或显示 "Not Found"

**原因**: 
- 浏览器缓存问题
- Vite 中间件处理异常

**解决步骤**:
```bash
# 1. 清理浏览器缓存
#    - 按 Ctrl+Shift+Delete 打开浏览器设置
#    - 选择清理缓存和Cookie

# 2. 清理Vite缓存
rm -rf node_modules/.vite

# 3. 刷新页面 (Ctrl+Shift+R)
```

### 4. API请求返回404

**症状**: 网络请求失败，看到 404 error

**原因**: 后端服务未启动或代理配置不正确

**解决步骤**:
```bash
# 1. 检查后端是否运行
#    访问 http://localhost:8080/api/test

# 2. 验证代理配置
#    - 检查 vite.config.js 中 proxy 配置
#    - 确保目标地址正确

# 3. 查看Vite日志
#    启用 proxy logLevel: 'debug' 查看详细日志
```

### 5. 热更新不生效

**症状**: 修改文件后页面不自动更新

**原因**: 文件监听失败

**解决步骤**:
```bash
# 1. 检查 vite.config.js 中的 watch 配置
#    确保 usePolling: true

# 2. 增加监听间隔
#    interval: 500  // 改为500ms

# 3. 清理并重启
#    停止服务，删除 node_modules/.vite，重新启动
```

## 📊 性能优化

### 提升首屏加载速度

1. **启用文件轮询监听**
   ```javascript
   watch: {
     usePolling: true,
     interval: 100  // 可根据CPU情况调整
   }
   ```

2. **优化依赖预构建**
   ```javascript
   optimizeDeps: {
     include: ['vue', 'vue-router', 'axios']
   }
   ```

3. **减少不必要的插件**
   - 评估每个 Vite 插件的必要性
   - 移除未使用的插件可大幅提升编译速度

## 🔗 关联服务

| 服务 | 地址 | 启动方式 |
|------|------|---------|
| 前端 | http://127.0.0.1:5173/ | `npm run dev` |
| 后端 | http://localhost:8080 | `mvn spring-boot:run` |
| MySQL | localhost:3306 | Docker 或本地服务 |

## 📝 日志查看

### 查看Vite输出日志

启动服务后，关注以下信息：

```
✓ VITE v7.3.0 ready in XXX ms
➜ Local: http://127.0.0.1:5173/
```

### 查看API代理日志

需要在 vite.config.js 中添加：

```javascript
proxy: {
  '/api': {
    // ...
    logLevel: 'debug'  // 启用调试日志
  }
}
```

## 🛠️ 环境变量配置

如需跨环境配置，可在项目根目录创建 `.env` 文件：

```env
VITE_API_URL=http://localhost:8080
VITE_APP_NAME=电商平台
```

在代码中使用：

```javascript
const apiUrl = import.meta.env.VITE_API_URL
```

## 💾 缓存清理

如遇到任何奇怪的问题，建议按顺序清理缓存：

```bash
# 1. 停止运行服务（Ctrl+C）

# 2. 清理Vite缓存
rm -rf node_modules/.vite

# 3. 清理npm缓存
npm cache clean --force

# 4. 清理浏览器缓存
#    浏览器设置 → 清理浏览数据

# 5. 重新启动
npm run dev
```

## ✅ 验证清单

启动完成后，检查以下项：

- [ ] 终端显示 "ready in XXX ms"
- [ ] 显示访问地址 http://127.0.0.1:5173/
- [ ] 浏览器能够打开该地址
- [ ] 页面能够加载（不显示空白或404）
- [ ] 修改文件后页面自动刷新
- [ ] 网络请求正常完成（查看开发者工具）

## 📞 技术支持

如问题持续存在，请检查：

1. **系统日志**: 查看浏览器开发者工具 (F12) 的 Console 和 Network 标签
2. **依赖版本**: 运行 `npm list` 检查依赖版本
3. **网络配置**: 检查防火墙或代理设置
4. **磁盘空间**: 确保有足够的磁盘空间

---

**最后更新**: 2026-01-05  
**维护者**: EasyMall 团队
