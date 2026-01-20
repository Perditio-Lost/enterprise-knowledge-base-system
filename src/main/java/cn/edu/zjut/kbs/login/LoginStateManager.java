package cn.edu.zjut.kbs.login;

import cn.edu.zjut.kbs.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis 版登录状态管理
 * 使用 Redis 存储失败次数和锁定状态
 */
@Component
public class LoginStateManager {
    
    @Autowired
    private RedisUtil redisUtil;
    
    // Redis Key 前缀
    private static final String FAIL_COUNT_PREFIX = "login:fail:";
    private static final String LOCK_PREFIX = "login:lock:";
    
    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_TIME_MINUTES = 30;

    // 1. 检查是否锁定
    public boolean isLocked(String username) {
        String lockKey = LOCK_PREFIX + username;
        return redisUtil.hasKey(lockKey);
    }

    // 2. 记录失败
    public void recordFailure(String username) {
        if (isLocked(username)) return;

        String failKey = FAIL_COUNT_PREFIX + username;
        String countStr = redisUtil.get(failKey);
        int count = (countStr == null) ? 0 : Integer.parseInt(countStr);
        
        // 计数 +1
        count++;
        
        // 如果失败次数 >= 5，则锁定
        if (count >= MAX_ATTEMPTS) {
            // 锁定账户 30 分钟
            String lockKey = LOCK_PREFIX + username;
            redisUtil.set(lockKey, "locked", LOCK_TIME_MINUTES, TimeUnit.MINUTES);
            // 删除失败计数
            redisUtil.delete(failKey);
        } else {
            // 更新失败计数，设置 30 分钟过期（与锁定时间一致）
            redisUtil.set(failKey, String.valueOf(count), LOCK_TIME_MINUTES, TimeUnit.MINUTES);
        }
    }

    // 3. 获取当前失败次数
    public int getFailCount(String username) {
        String failKey = FAIL_COUNT_PREFIX + username;
        String countStr = redisUtil.get(failKey);
        return (countStr == null) ? 5 : Integer.parseInt(countStr);
    }

    // 4. 清除状态（登录成功或重置时调用）
    public void clearState(String username) {
        redisUtil.delete(FAIL_COUNT_PREFIX + username);
        redisUtil.delete(LOCK_PREFIX + username);
    }

    // 5. 获取所有被锁定的用户数量 (用于监控)
    public long getLockedUserCount() {
        // 注意：这个方法在 Redis 中需要扫描所有 key，性能较差
        // 如果需要精确统计，建议使用 Redis 的 SCAN 命令或维护一个计数器
        // 这里简化处理，返回 0（实际场景中可以用其他方式实现）
        return 0;
    }
}