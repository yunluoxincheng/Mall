<template>
  <div class="test-page">
    <h2>网络请求测试</h2>
    <button @click="testApi">测试API请求</button>
    <button @click="testDirectRequest">测试直接请求</button>
    <div class="result">
      <h3>测试结果：</h3>
      <pre>{{ testResult }}</pre>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { login } from '@/api/manager'
import axios from '@/axios'

const testResult = ref('点击按钮开始测试')

const testApi = async () => {
  testResult.value = '正在测试 /api/admin/login 接口...'
  
  try {
    const response = await login('testuser', 'testpass')
    testResult.value = `API请求成功！\n状态码: ${response.status}\n响应数据: ${JSON.stringify(response.data, null, 2)}`
  } catch (error) {
    testResult.value = `API请求失败！\n错误信息: ${error.message}\n完整错误: ${JSON.stringify(error, null, 2)}`
  }
}

const testDirectRequest = async () => {
  testResult.value = '正在测试直接HTTP请求...'
  
  try {
    const response = await fetch('http://localhost:3000/admin/login', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        username: 'testuser',
        password: 'testpass'
      })
    })
    
    const data = await response.json()
    testResult.value = `直接请求成功！\n状态码: ${response.status}\n响应数据: ${JSON.stringify(data, null, 2)}`
  } catch (error) {
    testResult.value = `直接请求失败！\n错误信息: ${error.message}`
  }
}
</script>

<style scoped>
.test-page {
  padding: 20px;
  font-family: Arial, sans-serif;
}

button {
  margin: 10px;
  padding: 10px 20px;
  background: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

button:hover {
  background: #3390e6;
}

.result {
  margin-top: 20px;
  padding: 15px;
  background: #f5f5f5;
  border-radius: 4px;
}

pre {
  white-space: pre-wrap;
  word-wrap: break-word;
}
</style>