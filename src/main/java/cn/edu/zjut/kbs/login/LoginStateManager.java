package cn.edu.zjut.kbs.login;

import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 纯内存版登录状态管理 (无需 Redis)
 */
@Component
public class LoginStateManager {
    // 内存存储：失败次数 & 锁定时间
    // ConcurrentHashMap 是线程安全的，替代 Redis 的功能
    private final Map<String, Integer> failCounts = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> lockTable = new ConcurrentHashMap<>();

    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_TIME_MINUTES = 30;

    // 1. 检查是否锁定
    public boolean isLocked(String username) {
        LocalDateTime unlockTime = lockTable.get(username);
        if (unlockTime != null) {
            if (LocalDateTime.now().isBefore(unlockTime)) {
                return true; // 还在锁定时间内
            } else {
                // 锁定时间已过，自动移除
                lockTable.remove(username);
                failCounts.remove(username);
            }
        }
        return false;
    }

    // 2. 记录失败
    public void recordFailure(String username) {
        if (isLocked(username)) return;

        // 计数 +1
        failCounts.merge(username, 1, Integer::sum);

        // 如果失败次数 >= 5，则锁定
        if (failCounts.get(username) >= MAX_ATTEMPTS) {
            lockTable.put(username, LocalDateTime.now().plusMinutes(LOCK_TIME_MINUTES));
            failCounts.remove(username); // 锁定后重置计数
        }
    }

    // 3. 获取当前失败次数
    public int getFailCount(String username) {
        return failCounts.getOrDefault(username, 0);
    }

    // 4. 清除状态（登录成功或手动解锁时调用）
    public void clearState(String username) {
        failCounts.remove(username);
        lockTable.remove(username);
    }

    // 5. 获取所有被锁定的用户数量 (用于监控)
    public long getLockedUserCount() {
        // 清理一下过期的
        lockTable.entrySet().removeIf(e -> LocalDateTime.now().isAfter(e.getValue()));
        return lockTable.size();
    }
}