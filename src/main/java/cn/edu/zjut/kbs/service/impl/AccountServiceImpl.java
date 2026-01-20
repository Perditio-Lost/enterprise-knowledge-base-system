package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.dto.account.AccountProfileRequest;
import cn.edu.zjut.kbs.entity.Account;
import cn.edu.zjut.kbs.entity.Profile;
import cn.edu.zjut.kbs.enums.RoleEnum;
import cn.edu.zjut.kbs.login.LoginStateManager;
import cn.edu.zjut.kbs.login.LoginVerifier;
import cn.edu.zjut.kbs.login.PasswordValidator;
import cn.edu.zjut.kbs.repository.AccountRepository;
import cn.edu.zjut.kbs.repository.ProfileRepository;
import cn.edu.zjut.kbs.service.AccountService;
import cn.edu.zjut.kbs.service.EmailCodeService;
import cn.edu.zjut.kbs.util.PasswordHashUtil;
import cn.edu.zjut.kbs.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class AccountServiceImpl implements AccountService {
    @Autowired private AccountRepository accountRepository;
    @Autowired private ProfileRepository profileRepository;
    @Autowired private LoginVerifier loginVerifier;
    @Autowired private LoginStateManager stateManager;
    @Autowired private PasswordValidator passwordValidator;
    @Autowired private PasswordHashUtil passwordHashUtil;
    @Autowired private EmailCodeService emailCodeService;
    @Autowired private JwtUtil jwtUtil;

    @Override
    @Transactional
    public Account registerAccount(String username, String password, RoleEnum role, String email, String code) {
        // 1. 首先进行所有验证，确保不会浪费 ID
        if (accountRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }
        
        if (email != null && profileRepository.existsByEmail(email)) {
            throw new RuntimeException("邮箱已被其他用户绑定");
        }
        
        // 2. 验证邮箱验证码（在保存前完成）
        if (email != null && code != null) {
            if (!emailCodeService.verifyCode(email, code)) {  // 改为 !
                throw new RuntimeException("验证码错误或已过期");
            }
        }
        
        // 3. 所有验证通过后，才开始保存（这时才会分配 ID）
        Account acc = new Account();
        acc.setUsername(username);
        acc.setPwdHash(passwordHashUtil.hashPassword(password));
        acc.setRole(role != null ? role : RoleEnum.user);
        Account savedAccount = accountRepository.save(acc);
        
        // 4. 创建 Profile（验证成功后删除验证码）
        if (email != null && code != null) {
            emailCodeService.deleteCode(email);
        }
        
        Profile profile = new Profile();
        profile.setAccount(savedAccount);
        profile.setAvatarUrl("https://cn.cravatar.com/avatar/?d=mp");
        profile.setEmail(email);
        profileRepository.save(profile);
        
        return savedAccount;
    }

    @Override
    public Map<String, Object> loginAccount(String username, String password, RoleEnum role) {
        // 验证登录
        Account account = loginVerifier.verifyLogin(username, password, role);
        
        // 获取用户 Profile 信息
        Profile profile = profileRepository.findById(account.getId()).orElse(null);
        
        // 准备 Profile 数据
        String email = "";
        String avatarUrl = "";
        String fullName = "";
        String birthday = "";
        
        if (profile != null) {
            email = profile.getEmail() != null ? profile.getEmail() : "";
            avatarUrl = profile.getAvatarUrl() != null ? profile.getAvatarUrl() : "";
            fullName = profile.getFullName() != null ? profile.getFullName() : "";
            birthday = profile.getBirthday() != null ? profile.getBirthday().toString() : "";
        }
        
        // 生成 Token（包含所有 Profile 信息）
        String token = jwtUtil.generateToken(
            account.getUsername(), 
            account.getRole().name(), 
            account.getId(),
            email,
            avatarUrl,
            fullName,
            birthday
        );
        
        // 返回用户信息和 Token
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("username", account.getUsername());
        result.put("role", account.getRole().name());
        result.put("userId", account.getId());
        result.put("email", email);
        result.put("avatarUrl", avatarUrl);
        result.put("fullName", fullName);
        result.put("birthday", birthday);
        
        return result;
    }

    @Override
    public boolean verifyPassword(String username, String password) {
        return accountRepository.findByUsername(username)
                .map(a -> passwordValidator.validate(password, a.getPwdHash())).orElse(false);
    }

    @Override
    public boolean accountExists(String username) {
        return accountRepository.existsByUsername(username);
    }

    @Override
    public String getAccountStatus(String username) {
        if (!accountRepository.existsByUsername(username)) return "NOT_FOUND";
        return stateManager.isLocked(username) ? "LOCKED" : "NORMAL";
    }

    @Override
    public boolean unlockAccount(String username) {
        if (!accountRepository.existsByUsername(username)) return false;
        stateManager.clearState(username);
        return true;
    }

    @Override
    @Transactional
    public boolean updatePassword(String username, String oldPassword, String newPassword) {
        Account acc = accountRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("用户不存在"));
        if (!passwordValidator.validate(oldPassword, acc.getPwdHash())) return false;
        acc.setPwdHash(passwordHashUtil.hashPassword(newPassword));  // 使用哈希工具加密
        accountRepository.save(acc);
        return true;
    }

    @Override
    @Transactional
    public void resetPassword(String username, String email, String code, String newPassword) {
        // 1. 验证用户名是否存在
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户名不存在"));
        
        // 2. 验证邮箱是否匹配
        Profile profile = profileRepository.findById(account.getId())
                .orElseThrow(() -> new RuntimeException("用户信息不存在"));
        
        if (profile.getEmail() == null || !profile.getEmail().equals(email)) {
            throw new RuntimeException("邮箱与该账户不匹配");
        }
        
        // 3. 验证验证码
        if (!emailCodeService.verifyCode(email, code)) {  // 改为 !
            throw new RuntimeException("验证码错误或已过期");
        }
        
        // 4. 重置密码
        account.setPwdHash(passwordHashUtil.hashPassword(newPassword));
        accountRepository.save(account);
        
        // 5. 删除验证码
        emailCodeService.deleteCode(email);
        
        // 6. 清除登录失败记录和锁定状态
        stateManager.clearState(username);
    }

    @Override
    @Transactional
    public boolean deleteAccount(String username) {
        if (!accountRepository.existsByUsername(username)) return false;
        accountRepository.deleteByUsername(username);
        stateManager.clearState(username);
        return true;
    }

    @Override
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    @Override
    public List<AccountProfileRequest> getAllAccountsWithProfile() {
        List<Account> accounts = accountRepository.findAll();
        List<AccountProfileRequest> dtoList = new ArrayList<>();
        
        for (Account account : accounts) {
            AccountProfileRequest dto = new AccountProfileRequest();
            
            // 设置 Account 信息
            dto.setId(account.getId());
            dto.setUsername(account.getUsername());
            dto.setRole(account.getRole());
            dto.setCreatedAt(account.getCreatedAt());
            
            // 获取并设置 Profile 信息
            Profile profile = profileRepository.findById(account.getId()).orElse(null);
            if (profile != null) {
                dto.setEmail(profile.getEmail());
                dto.setAvatarUrl(profile.getAvatarUrl());
                dto.setFullName(profile.getFullName());
                dto.setBirthday(profile.getBirthday());
            }
            
            dtoList.add(dto);
        }
        
        return dtoList;
    }

    @Override
    public Map<String, Object> getSystemMonitoringInfo() {
        Map<String, Object> map = new HashMap<>();
        map.put("total_users", accountRepository.count());
        map.put("locked_users", stateManager.getLockedUserCount());
        map.put("status", "Running");
        return map;
    }

    @Override
    public Account getAccountByUsername(String username) {
        return accountRepository.findByUsername(username).orElse(null);
    }

    @Override
    @Transactional
    public boolean promoteToManager(String username) {
        try {
            Account account = accountRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            // 检查是否已经是 manager 或 root
            if (account.getRole() == RoleEnum.manager) {
                throw new RuntimeException("用户已经是管理员");
            }
            if (account.getRole() == RoleEnum.root) {
                throw new RuntimeException("Root 用户不需要提权");
            }
            
            // 提权为 manager
            account.setRole(RoleEnum.manager);
            accountRepository.save(account);
            return true;
        } catch (Exception e) {
            log.error("提权失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    @Transactional
    public boolean demoteToUser(String username) {
        try {
            Account account = accountRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            // 检查是否已经是 user
            if (account.getRole() == RoleEnum.user) {
                throw new RuntimeException("用户已经是普通用户");
            }
            if (account.getRole() == RoleEnum.root) {
                throw new RuntimeException("Root 用户不可降权");
            }
            
            // 降权为 user
            account.setRole(RoleEnum.user);
            accountRepository.save(account);
            return true;
        } catch (Exception e) {
            log.error("降权失败: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public void updateAccount(Account account) {
        accountRepository.save(account);
    }
}