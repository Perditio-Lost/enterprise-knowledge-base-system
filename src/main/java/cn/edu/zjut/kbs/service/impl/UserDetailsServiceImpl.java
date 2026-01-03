package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.entity.Account;
import cn.edu.zjut.kbs.enums.RoleEnum;
import cn.edu.zjut.kbs.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private AccountRepository accountRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = accountRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        // 根据用户角色设置权限
        List<GrantedAuthority> authorities = new ArrayList<>();
        RoleEnum role = account.getRole();
        
        if (role != null) {
            // 将用户角色转换为Spring Security权限格式
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.name()));
        } else {
            // 默认为普通用户权限
            authorities.add(new SimpleGrantedAuthority("ROLE_user"));
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(account.getUsername())
                .password(account.getPwdHash())
                .authorities(authorities)
                .build();
    }
}