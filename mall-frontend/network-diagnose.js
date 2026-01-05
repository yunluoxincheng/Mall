// 网络诊断脚本
// 在浏览器控制台运行此脚本帮助诊断网络面板问题

function diagnoseNetwork() {
  console.log('=== 网络诊断开始 ===');
  
  // 检查代理配置
  console.log('1. 检查Vite代理配置:');
  console.log('   - 当前URL:', window.location.href);
  console.log('   - 开发服务器端口: 5173');
  console.log('   - 代理目标: http://localhost:3000/');
  
  // 测试API端点
  console.log('\n2. 测试API端点:');
  testEndpoint('/api/admin/login', 'POST');
  testEndpoint('/api', 'GET');
  
  // 检查浏览器设置
  console.log('\n3. 浏览器网络面板设置:');
  console.log('   - 确保网络面板记录已开启（红点按钮）');
  console.log('   - 检查过滤器：选择"All"，取消勾选"Hide data URLs"');
  console.log('   - 尝试Ctrl+F5强制刷新页面');
  
  console.log('\n=== 网络诊断结束 ===');
}

async function testEndpoint(url, method) {
  try {
    console.log(`   - 测试 ${method} ${url}`);
    const response = await fetch(url, {
      method: method,
      headers: {
        'Content-Type': 'application/json'
      },
      body: method === 'POST' ? JSON.stringify({ test: true }) : null
    });
    
    console.log(`     ✅ 请求成功 - 状态码: ${response.status}`);
  } catch (error) {
    console.log(`     ❌ 请求失败 - ${error.message}`);
  }
}

// 添加全局函数方便调用
window.diagnoseNetwork = diagnoseNetwork;

console.log('网络诊断脚本已加载');
console.log('在控制台输入 diagnoseNetwork() 开始诊断');