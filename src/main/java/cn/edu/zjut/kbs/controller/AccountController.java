package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.dto.account.*;
import cn.edu.zjut.kbs.entity.Account;
import cn.edu.zjut.kbs.service.AccountService;
import cn.edu.zjut.kbs.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    private static final Logger log = LoggerFactory.getLogger(AccountController.class);
    
    @Autowired 
    private AccountService accountService;
    
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public Result<Account> register(@RequestBody RegisterRequest req) {
        try {
            log.info("收到注册请求: username={}, role={}, email={}", req.getUsername(), req.getRole(), req.getEmail());
            Account account = accountService.registerAccount(req.getUsername(), req.getPassword(), req.getRole(), req.getEmail(), req.getCode());
            log.info("注册成功: id={}, username={}", account.getId(), account.getUsername());
            return Result.success(account);
        } catch (Exception e) {
            log.error("注册失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest req) {
        try {
            Map<String, Object> loginResult = accountService.loginAccount(req.getUsername(), req.getPassword(), req.getRole());
            return Result.success(loginResult);
        } catch (Exception e) { 
            return Result.error(e.getMessage()); 
        }
    }

    @PostMapping("/update-password")
    public Result<String> updatePwd(@RequestBody UpdatePwdRequest req) {
        return accountService.updatePassword(req.getUsername(), req.getOldPassword(), req.getNewPassword()) ?
                Result.success("修改成功") : Result.error("旧密码错误");
    }

    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam String username) {
        return accountService.deleteAccount(username) ? Result.success("删除成功") : Result.error("失败");
    }

    @PostMapping("/unlock")
    public Result<String> unlock(@RequestParam String username) {
        return accountService.unlockAccount(username) ? Result.success("解锁成功") : Result.error("失败");
    }

    @GetMapping("/status")
    public Result<String> status(@RequestParam String username) {
        return Result.success(accountService.getAccountStatus(username));
    }

    @GetMapping("/list")
    public Result<List<Account>> list() {
        return Result.success(accountService.getAllAccounts());
    }

    @GetMapping("/monitor")
    public Result<Map<String, Object>> monitor() {
        return Result.success(accountService.getSystemMonitoringInfo());
    }

    @PostMapping("/reset-password")
    public Result<String> resetPassword(@RequestBody ResetPasswordRequest req) {
        try {
            log.info("收到重置密码请求: username={}, email={}", req.getUsername(), req.getEmail());
            accountService.resetPassword(req.getUsername(), req.getEmail(), req.getCode(), req.getNewPassword());
            log.info("密码重置成功: username={}", req.getUsername());
            return Result.success("密码重置成功");
        } catch (Exception e) {
            log.error("密码重置失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有账户（仅 Root 用户）
     */
    @GetMapping("/all")
    public Result<List<AccountProfileRequest>> getAllAccounts(HttpServletRequest request) {
        try {
            // 验证 Root 权限
            if (!isRootUser(request)) {
                log.warn("非 Root 用户尝试获取所有账户列表");
                return Result.error("没有权限，仅 Root 用户可以查看所有账户");
            }
            
            log.info("Root 用户获取所有账户列表");
            List<AccountProfileRequest> accounts = accountService.getAllAccountsWithProfile();
            return Result.success(accounts);
        } catch (Exception e) {
            log.error("获取账户列表失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 提权：user → manager（仅 Root 用户）
     */
    @PostMapping("/promote")
    public Result<String> promoteUser(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            // 验证 Root 权限
            if (!isRootUser(request)) {
                log.warn("非 Root 用户尝试提权操作");
                return Result.error("没有权限，仅 Root 用户可以执行提权操作");
            }
            
            String username = params.get("username");
            if (username == null || username.trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            
            log.info("Root 用户执行提权操作: username={}", username);
            boolean success = accountService.promoteToManager(username);
            
            if (success) {
                log.info("提权成功: username={}", username);
                return Result.success("提权成功");
            } else {
                return Result.error("提权失败，请检查用户是否存在或已是管理员");
            }
        } catch (Exception e) {
            log.error("提权操作失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 降权：manager → user（仅 Root 用户）
     */
    @PostMapping("/demote")
    public Result<String> demoteManager(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            // 验证 Root 权限
            if (!isRootUser(request)) {
                log.warn("非 Root 用户尝试降权操作");
                return Result.error("没有权限，仅 Root 用户可以执行降权操作");
            }
            
            String username = params.get("username");
            if (username == null || username.trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            
            log.info("Root 用户执行降权操作: username={}", username);
            boolean success = accountService.demoteToUser(username);
            
            if (success) {
                log.info("降权成功: username={}", username);
                return Result.success("降权成功");
            } else {
                return Result.error("降权失败，请检查用户是否存在或已是普通用户");
            }
        } catch (Exception e) {
            log.error("降权操作失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 注销账户（仅 Root 用户）
     */
    @DeleteMapping("/delete/{username}")
    public Result<String> deleteAccount(@PathVariable String username, HttpServletRequest request) {
        try {
            // 验证 Root 权限
            if (!isRootUser(request)) {
                log.warn("非 Root 用户尝试注销账户");
                return Result.error("没有权限，仅 Root 用户可以注销账户");
            }
            
            // 防止删除 Root 账户
            Account account = accountService.getAccountByUsername(username);
            if (account != null && "root".equalsIgnoreCase(account.getRole().name())) {
                log.warn("尝试删除 Root 账户");
                return Result.error("Root 账户不可删除");
            }
            
            log.info("Root 用户执行注销操作: username={}", username);
            boolean success = accountService.deleteAccount(username);
            
            if (success) {
                log.info("注销成功: username={}", username);
                return Result.success("注销成功");
            } else {
                return Result.error("注销失败，用户不存在");
            }
        } catch (Exception e) {
            log.error("注销账户失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 验证当前用户是否为 Root
     */
    private boolean isRootUser(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return false;
            }
            
            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return false;
            }
            
            String role = jwtUtil.getRoleFromToken(token);
            return "root".equalsIgnoreCase(role);
        } catch (Exception e) {
            log.error("验证 Root 权限失败: {}", e.getMessage());
            return false;
        }
    }
}