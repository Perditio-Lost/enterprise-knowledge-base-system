package cn.edu.zjut.kbs.service;
import cn.edu.zjut.kbs.entity.Account;
import cn.edu.zjut.kbs.enums.RoleEnum;
import java.util.List;
import java.util.Map;

public interface AccountService {
    Account registerAccount(String username, String password, RoleEnum role, String email, String code);
    Map<String, Object> loginAccount(String username, String password, RoleEnum role);
    boolean verifyPassword(String username, String password);
    boolean accountExists(String username);
    String getAccountStatus(String username);
    boolean unlockAccount(String username);
    boolean updatePassword(String username, String oldPassword, String newPassword);
    void resetPassword(String username, String email, String code, String newPassword);
    boolean deleteAccount(String username);
    List<Account> getAllAccounts();
    Map<String, Object> getSystemMonitoringInfo();
}