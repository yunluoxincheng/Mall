import { fileURLToPath, URL } from 'node:url'
import fs from 'fs'
import path from 'path'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'
import WindiCSS from 'vite-plugin-windicss'

// 自定义插件处理Hash模式路由
function hashModePlugin() {
  return {
    name: 'hash-mode',
    configureServer(server) {
      // 返回一个中间件处理函数
      server.middlewares.use((req, res, next) => {
        const url = req.url;
        
        // 1. 允许所有静态资源和特殊请求直接通过
        if (url === '/' ||
            url === '/index.html' ||
            url.startsWith('/src/') ||
            url.startsWith('/node_modules/') ||
            url.startsWith('/api/') ||
            url.startsWith('/@') ||
            url.startsWith('/__') ||
            url.includes('favicon') ||
            url.includes('.')  // 所有包含点的请求（资源、样式等）
        ) {
          return next();
        }
        
        // 2. 对于其他所有请求，返回index.html以支持Hash路由
        const indexPath = path.resolve(process.cwd(), 'index.html');
        if (fs.existsSync(indexPath)) {
          res.setHeader('Content-Type', 'text/html; charset=UTF-8');
          res.setHeader('Cache-Control', 'no-cache');
          fs.createReadStream(indexPath).pipe(res);
        } else {
          res.statusCode = 404;
          res.end('index.html not found');
        }
      });
    }
  };
}

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
    WindiCSS(),
    hashModePlugin()

  ],
  base: '/',
  server: {
    port: 5173,
    host: '127.0.0.1',
    open: false,
    middlewareMode: false,
    cors: true,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false,
        rewrite: (path) => path,
        configure: (proxy, options) => {
          proxy.on('error', (err, req, res) => {
            console.log('proxy error', err);
          });
          proxy.on('proxyReq', (proxyReq, req, res) => {
            console.log('Sending Request:', req.method, req.url);
          });
          proxy.on('proxyRes', (proxyRes, req, res) => {
            console.log('Received Response:', proxyRes.statusCode, req.url);
          });
        }
      },
    },
    watch: {
      usePolling: true,
      interval: 100
    }
  },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
})