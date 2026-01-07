package cn.edu.zjut.kbs.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. 关闭 CSRF (开发阶段建议关闭)
                .csrf().disable()
                // 2. 允许跨域
                .cors().and()
                // 3. 允许 H2 控制台使用 iframe (这一步对 H2 很重要！)
                .headers().frameOptions().disable().and()
                .authorizeHttpRequests()
                // 放行登录、注册接口
                .requestMatchers("/api/account/**").permitAll()
                // 放行搜索接口
                .requestMatchers("/api/search/**").permitAll()
                // 放行 H2 控制台
                .requestMatchers("/h2-console/**").permitAll()
                // 放行前端静态资源
                .requestMatchers("/", "/index.html", "/favicon.ico", "/assets/**").permitAll()
                // 其他接口需要认证（但认证逻辑在业务层实现）
                .anyRequest().permitAll();

        return http.build();
    }
    
    // 配置静态资源不经过Spring Security过滤器
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring()
                .requestMatchers("/", "/index.html", "/favicon.ico", "/assets/**");
    }
}