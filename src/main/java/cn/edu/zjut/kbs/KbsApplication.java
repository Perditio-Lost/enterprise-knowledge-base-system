package cn.edu.zjut.kbs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationListener;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableAsync;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

@SpringBootApplication
@EnableAsync  // 启用异步支持
public class KbsApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(KbsApplication.class);

        app.addListeners((ApplicationListener<ApplicationReadyEvent>) event -> {
            Environment env = event.getApplicationContext().getEnvironment();
            String port = env.getProperty("local.server.port", env.getProperty("server.port", "8080"));
            String contextPath = env.getProperty("server.servlet.context-path", "");

            System.out.println();
            System.out.println("==================================================");
            System.out.println("  Vue 页面已打包到 Spring Boot static 目录");
            System.out.println("  本地访问: http://localhost:" + port + contextPath);

            // 遍历所有网卡，输出非回环 IPv4 地址（包括局域网和 Tailscale 虚拟网卡）
            try {
                Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
                while (interfaces.hasMoreElements()) {
                    NetworkInterface ni = interfaces.nextElement();
                    if (!ni.isUp() || ni.isLoopback()) continue; // 跳过未启用或回环网卡

                    Enumeration<InetAddress> addresses = ni.getInetAddresses();
                    while (addresses.hasMoreElements()) {
                        InetAddress addr = addresses.nextElement();
                        String ip = addr.getHostAddress();
                        if (!addr.isLoopbackAddress() && !ip.contains(":")) { // 排除 IPv6
                            System.out.printf("  可访问地址 [%s]: http://%s:%s%s%n", ni.getName(), ip, port, contextPath);
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("获取本机 IP 失败: " + e.getMessage());
            }

            System.out.println("==================================================");
            System.out.println();
        });

        app.run(args);
    }
}