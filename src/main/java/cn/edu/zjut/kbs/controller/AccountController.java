package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.dto.*;
import cn.edu.zjut.kbs.entity.Account;
import cn.edu.zjut.kbs.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    @Autowired private AccountService accountService;

    @PostMapping("/register")
    public Result<Account> register(@RequestBody RegisterRequest req) {
        try {
            return Result.success(accountService.registerAccount(req.getUsername(), req.getPassword(), req.getRole()));
        } catch (Exception e) { return Result.error(e.getMessage()); }
    }

    @PostMapping("/login")
    public Result<Account> login(@RequestBody LoginRequest req) {
        try {
            Account acc = accountService.loginAccount(req.getUsername(), req.getPassword());
            acc.setPwdHash(null); // 安全处理
            return Result.success(acc);
        } catch (Exception e) { return Result.error(e.getMessage()); }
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
}