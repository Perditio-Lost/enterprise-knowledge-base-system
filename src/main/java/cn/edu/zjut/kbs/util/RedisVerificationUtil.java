package cn.edu.zjut.kbs.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Redis验证工具类
 * 用于验证文件文档是否成功存储到Redis中
 */
@Component
public class RedisVerificationUtil {
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    /**
     * 获取所有文件文档相关的Redis键
     */
    public Set<String> getFileDocumentKeys() {
        return redisTemplate.keys("file:doc:*");
    }
    
    /**
     * 检查特定文档是否存储在Redis中
     */
    public boolean isDocumentInRedis(Integer documentId) {
        String key = "file:doc:" + documentId;
        return redisTemplate.hasKey(key);
    }
    
    /**
     * 从Redis获取文档内容
     */
    public String getDocumentContentFromRedis(Integer documentId) {
        String key = "file:doc:" + documentId;
        return redisTemplate.opsForValue().get(key);
    }
    
    /**
     * 打印所有文件文档的Redis键和内容长度
     */
    public void printFileDocumentsInRedis() {
        Set<String> keys = getFileDocumentKeys();
        System.out.println("Redis中存储的文件文档数量: " + keys.size());
        for (String key : keys) {
            String content = redisTemplate.opsForValue().get(key);
            System.out.println("Key: " + key + ", 内容长度: " + (content != null ? content.length() : 0));
        }
    }
}