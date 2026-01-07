package cn.edu.zjut.kbs.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. 关闭 CSRF（JWT + 前后端分离场景）
                .csrf(AbstractHttpConfigurer::disable)

                // 2. 启用 CORS（由 CorsConfigurationSource 提供配置）
                .cors(Customizer.withDefaults())

                // 3. 统一 Header 安全策略（不再允许 iframe）
                .headers(headers -> headers
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                )

                // 4. 授权规则
                .authorizeHttpRequests(auth -> auth
                        // 登录 / 注册
                        .requestMatchers("/api/account/**").permitAll()

                        // 邮箱验证码
                        .requestMatchers("/api/email/**").permitAll()

                        // 搜索接口
                        .requestMatchers("/api/search/**").permitAll()

                        // Swagger
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // 前端静态资源
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/favicon.ico",
                                "/assets/**"
                        ).permitAll()

                        // 其余接口：当前阶段全部放行
                        // 后续接入 JWT Filter 后改为 authenticated()
                        .anyRequest().permitAll()
                );
        return http.build();
    }

    // 配置静态资源不经过Spring Security过滤器
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring()
                .requestMatchers("/", "/index.html", "/favicon.ico", "/assets/**", 
                                 "/swagger-ui/**", "/v3/api-docs/**");
    }
}