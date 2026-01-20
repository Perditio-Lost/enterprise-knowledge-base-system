package cn.edu.zjut.kbs.login;

import cn.edu.zjut.kbs.entity.Account;
import cn.edu.zjut.kbs.enums.RoleEnum;
import cn.edu.zjut.kbs.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class LoginVerifier {
    @Autowired private AccountRepository accountRepository;
    @Autowired private LoginStateManager stateManager;
    @Autowired private PasswordValidator passwordValidator;

    public Account verifyLogin(String username, String password, RoleEnum requestedRole) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (stateManager.isLocked(username)) {
            throw new RuntimeException("账户已被锁定，请30分钟后再试");
        }

        // 验证角色是否匹配
        if (requestedRole != null && !account.getRole().equals(requestedRole)) {
            stateManager.recordFailure(username);
            throw new RuntimeException("角色不匹配，请选择正确的登录角色");
        }

        if (!passwordValidator.validate(password, account.getPwdHash())) {
            stateManager.recordFailure(username);
            int count = stateManager.getFailCount(username);
            throw new RuntimeException("密码错误，已失败 " + count + " 次 (5次将锁定)");
        }

        stateManager.clearState(username); // 登录成功清空状态
        return account;
    }
}