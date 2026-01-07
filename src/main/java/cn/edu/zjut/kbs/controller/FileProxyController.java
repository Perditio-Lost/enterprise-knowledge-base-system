package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * 文件代理控制器
 * 用于解决前端访问 OSS 文件的 CORS 问题
 */
@Slf4j
@RestController
@RequestMapping("/api/file-proxy")
public class FileProxyController {

    /**
     * 代理获取文件内容
     * @param fileUrl 文件URL（需要URL编码）
     * @return 文件内容
     */
    @GetMapping("/fetch")
    public ResponseEntity<String> fetchFileContent(@RequestParam String fileUrl) {
        try {
            log.info("代理获取文件: {}", fileUrl);
            
            URL url = new URL(fileUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            
            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                log.error("获取文件失败，HTTP状态码: {}", responseCode);
                return ResponseEntity.status(responseCode).body("获取文件失败");
            }
            
            // 读取文件内容
            StringBuilder content = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line).append("\n");
                }
            }
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            headers.set("Content-Type", "text/plain; charset=utf-8");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(content.toString());
                    
        } catch (Exception e) {
            log.error("代理获取文件失败: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 代理下载文件
     * @param fileUrl 文件URL（需要URL编码）
     * @return 文件流
     */
    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadFile(@RequestParam String fileUrl) {
        try {
            log.info("代理下载文件: {}", fileUrl);
            
            URL url = new URL(fileUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(30000); // 下载超时设置长一些
            
            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                log.error("下载文件失败，HTTP状态码: {}", responseCode);
                return ResponseEntity.status(responseCode).build();
            }
            
            // 读取文件内容
            byte[] fileContent = connection.getInputStream().readAllBytes();
            
            // 提取文件名
            String fileName = fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
            // 处理URL编码的文件名
            try {
                fileName = java.net.URLDecoder.decode(fileName, StandardCharsets.UTF_8);
            } catch (Exception e) {
                log.warn("文件名解码失败: {}", fileName);
            }
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", 
                new String(fileName.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1));
            headers.setContentLength(fileContent.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileContent);
                    
        } catch (Exception e) {
            log.error("代理下载文件失败: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
