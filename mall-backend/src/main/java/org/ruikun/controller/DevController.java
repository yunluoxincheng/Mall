package org.ruikun.controller;

import lombok.RequiredArgsConstructor;
import org.ruikun.mapper.UserMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 开发调试控制器 - 用于诊断连接问题
 */
@RestController
@RequestMapping("/api/dev")
@RequiredArgsConstructor
public class DevController {

    private final StringRedisTemplate redisTemplate;
    private final UserMapper userMapper;

    /**
     * 健康检查 - 检查数据库和 Redis 连接
     */
    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> checks = new HashMap<>();

        // 检查数据库连接
        boolean dbOk = false;
        String dbMessage = "";
        try {
            long count = userMapper.selectCount(null);
            dbOk = true;
            dbMessage = "数据库连接正常，用户数: " + count;
        } catch (Exception e) {
            dbMessage = "数据库连接失败: " + e.getMessage();
        }
        checks.put("database", Map.of("status", dbOk ? "OK" : "FAILED", "message", dbMessage));

        // 检查 Redis 连接
        boolean redisOk = false;
        String redisMessage = "";
        try {
            redisTemplate.opsForValue().set("health_check", "ping", 5, java.util.concurrent.TimeUnit.SECONDS);
            String pong = redisTemplate.opsForValue().get("health_check");
            redisOk = "ping".equals(pong);
            redisMessage = redisOk ? "Redis 连接正常" : "Redis 连接异常";
        } catch (Exception e) {
            redisMessage = "Redis 连接失败: " + e.getMessage();
        }
        checks.put("redis", Map.of("status", redisOk ? "OK" : "FAILED", "message", redisMessage));

        result.put("success", dbOk && redisOk);
        result.put("checks", checks);
        return result;
    }
}
