package cn.edu.zjut.kbs.service;
import cn.edu.zjut.kbs.entity.Account;
import cn.edu.zjut.kbs.enums.RoleEnum;
import java.util.List;
import java.util.Map;

public interface AccountService {
    Account registerAccount(String username, String password, RoleEnum role);
    Account loginAccount(String username, String password, RoleEnum role);
    boolean verifyPassword(String username, String password);
    boolean accountExists(String username);
    String getAccountStatus(String username);
    boolean unlockAccount(String username);
    boolean updatePassword(String username, String oldPassword, String newPassword);
    boolean deleteAccount(String username);
    List<Account> getAllAccounts();
    Map<String, Object> getSystemMonitoringInfo();
}