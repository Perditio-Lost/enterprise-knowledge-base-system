package cn.edu.zjut.kbs.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableJpaRepositories(
    basePackages = "cn.edu.zjut.kbs.repository"
)
@EnableTransactionManagement
public class DatabaseConfig {
}