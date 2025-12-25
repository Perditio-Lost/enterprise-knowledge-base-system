package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.entity.Account;
import cn.edu.zjut.kbs.enums.RoleEnum;
import cn.edu.zjut.kbs.login.LoginStateManager;
import cn.edu.zjut.kbs.login.LoginVerifier;
import cn.edu.zjut.kbs.login.PasswordValidator;
import cn.edu.zjut.kbs.repository.AccountRepository;
import cn.edu.zjut.kbs.service.AccountService;
import cn.edu.zjut.kbs.util.PasswordHashUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AccountServiceImpl implements AccountService {
    @Autowired private AccountRepository accountRepository;
    @Autowired private LoginVerifier loginVerifier;
    @Autowired private LoginStateManager stateManager;
    @Autowired private PasswordValidator passwordValidator;
    @Autowired private PasswordHashUtil passwordHashUtil;

    @Override
    @Transactional
    public Account registerAccount(String username, String password, RoleEnum role) {
        if (accountRepository.existsByUsername(username)) throw new RuntimeException("用户名已存在");
        Account acc = new Account();
        acc.setUsername(username);
        acc.setPwdHash(passwordHashUtil.hashPassword(password));  // 使用哈希工具加密
        acc.setRole(role != null ? role : RoleEnum.user);
        return accountRepository.save(acc);
    }

    @Override
    public Account loginAccount(String username, String password, RoleEnum role) {
        return loginVerifier.verifyLogin(username, password, role);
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
    public Map<String, Object> getSystemMonitoringInfo() {
        Map<String, Object> map = new HashMap<>();
        map.put("total_users", accountRepository.count());
        map.put("locked_users", stateManager.getLockedUserCount());
        map.put("status", "Running");
        return map;
    }
}