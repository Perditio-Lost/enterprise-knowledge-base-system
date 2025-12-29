package cn.edu.zjut.kbs.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis 工具类
 */
@Component
public class RedisUtil {
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    /**
     * 设置键值（带过期时间）
     */
    public void set(String key, String value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
        // 打印Redis中存储的内容
        if (value != null && value.length() > 0) {
            System.out.println("Redis存储: " + value);
        }
    }
    
    /**
     * 获取值
     */
    public String get(String key) {
        return redisTemplate.opsForValue().get(key);
    }
    
    /**
     * 删除键
     */
    public void delete(String key) {
        redisTemplate.delete(key);
    }
    
    /**
     * 判断键是否存在
     */
    public boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }
    
    /**
     * 获取匹配模式的键
     */
    public java.util.Set<String> getKeys(String pattern) {
        return redisTemplate.keys(pattern);
    }
}
