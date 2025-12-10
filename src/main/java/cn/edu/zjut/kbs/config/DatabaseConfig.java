package cn.edu.zjut.kbs.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "cn.edu.zjut.kbs.repository")
public class DatabaseConfig {
}