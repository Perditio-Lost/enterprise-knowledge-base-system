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

            // 使用 StringBuilder 构建输出内容，避免被日志截断
            StringBuilder output = new StringBuilder();
            output.append("\n");
            output.append("==========================================================\n");
            output.append("Vue 页面已打包到 Spring Boot static 目录\n");
            output.append("\n");
            output.append("本地访问地址:\n");
            output.append("http://localhost:").append(port).append(contextPath).append("\n");

            // 遍历所有网卡，输出非回环 IPv4 地址（包括局域网和 Tailscale 虚拟网卡）
            try {
                Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
                output.append("\n");
                output.append("网络访问地址:\n");
                while (interfaces.hasMoreElements()) {
                    NetworkInterface ni = interfaces.nextElement();
                    if (!ni.isUp() || ni.isLoopback()) continue; // 跳过未启用或回环网卡

                    Enumeration<InetAddress> addresses = ni.getInetAddresses();
                    while (addresses.hasMoreElements()) {
                        InetAddress addr = addresses.nextElement();
                        String ip = addr.getHostAddress();
                        if (!addr.isLoopbackAddress() && !ip.contains(":")) { // 排除 IPv6
                            output.append(String.format("[%s] http://%s:%s%s%n", ni.getName(), ip, port, contextPath));
                        }
                    }
                }
            } catch (Exception e) {
                output.append("获取网络地址失败: ").append(e.getMessage()).append("\n");
            }

            // 添加 API 文档访问地址
            output.append("\n");
            output.append("API 文档地址:\n");
            output.append("http://localhost:").append(port).append(contextPath).append("/swagger-ui/index.html\n");
            output.append("\n");
            output.append("==========================================================\n");
            output.append("\n");

            // 一次性输出所有内容，避免被日志截断
            System.out.print(output.toString());
        });

        app.run(args);
    }
}