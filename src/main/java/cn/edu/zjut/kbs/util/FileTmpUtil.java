package cn.edu.zjut.kbs.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * 文件临时存储工具类
 * 用于将前端上传的文件暂存到本地临时目录 /data/tmp/{num}/
 */
@Slf4j
@Component
public class FileTmpUtil {
    
    /**
     * 基础临时目录路径
     */
    private static final String TMP_BASE_DIR = "/data/tmp";
    
    /**
     * Windows 系统的临时目录路径（开发环境）
     */
    private static final String TMP_BASE_DIR_WIN = "D:/data/tmp";
    
    /**
     * 暂存文件到临时目录
     * 
     * @param file 上传的文件
     * @param num 业务编号（用作子目录名）
     * @return 暂存后的文件完整路径
     * @throws IOException 文件操作失败时抛出异常
     */
    public String saveToTmp(MultipartFile file, String num) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        
        if (num == null || num.trim().isEmpty()) {
            throw new IllegalArgumentException("业务编号不能为空");
        }
        
        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            originalFilename = "unnamed_file";
        }
        
        // 创建目标目录
        Path tmpDir = createTmpDirectory(num);
        
        // 生成目标文件路径
        Path targetPath = tmpDir.resolve(originalFilename);
        
        // 如果文件已存在，添加时间戳避免覆盖
        if (Files.exists(targetPath)) {
            String nameWithoutExt = getFileNameWithoutExtension(originalFilename);
            String extension = getFileExtension(originalFilename);
            String timestamp = String.valueOf(System.currentTimeMillis());
            originalFilename = nameWithoutExt + "_" + timestamp + extension;
            targetPath = tmpDir.resolve(originalFilename);
        }
        
        // 保存文件
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.info("文件暂存成功: num={}, filename={}, path={}", num, originalFilename, targetPath);
            return targetPath.toString();
        } catch (IOException e) {
            log.error("文件暂存失败: num={}, filename={}, error={}", num, originalFilename, e.getMessage(), e);
            throw new IOException("文件暂存失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 将本地文件复制到临时目录
     * 
     * @param sourceFile 源文件
     * @param num 业务编号
     * @return 暂存后的文件完整路径
     * @throws IOException 文件操作失败时抛出异常
     */
    public String copyToTmp(File sourceFile, String num) throws IOException {
        if (sourceFile == null || !sourceFile.exists()) {
            throw new IllegalArgumentException("源文件不存在");
        }
        
        if (num == null || num.trim().isEmpty()) {
            throw new IllegalArgumentException("业务编号不能为空");
        }
        
        // 创建目标目录
        Path tmpDir = createTmpDirectory(num);
        
        // 生成目标文件路径
        String filename = sourceFile.getName();
        Path targetPath = tmpDir.resolve(filename);
        
        // 复制文件
        try {
            Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.info("文件复制到临时目录成功: num={}, filename={}, path={}", num, filename, targetPath);
            return targetPath.toString();
        } catch (IOException e) {
            log.error("文件复制失败: num={}, filename={}, error={}", num, filename, e.getMessage(), e);
            throw new IOException("文件复制失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 获取临时目录中的文件
     * 
     * @param num 业务编号
     * @param filename 文件名
     * @return 文件对象，如果不存在返回 null
     */
    public File getFile(String num, String filename) {
        try {
            Path tmpDir = getTmpDirectory(num);
            Path filePath = tmpDir.resolve(filename);
            
            if (Files.exists(filePath)) {
                return filePath.toFile();
            }
        } catch (Exception e) {
            log.error("获取临时文件失败: num={}, filename={}, error={}", num, filename, e.getMessage());
        }
        
        return null;
    }
    
    /**
     * 删除临时目录及其中的所有文件
     * 
     * @param num 业务编号
     * @return 是否删除成功
     */
    public boolean deleteTmpDirectory(String num) {
        if (num == null || num.trim().isEmpty()) {
            return false;
        }
        
        try {
            Path tmpDir = getTmpDirectory(num);
            
            if (Files.exists(tmpDir)) {
                deleteDirectoryRecursively(tmpDir.toFile());
                log.info("临时目录删除成功: num={}, path={}", num, tmpDir);
                return true;
            }
        } catch (Exception e) {
            log.error("删除临时目录失败: num={}, error={}", num, e.getMessage(), e);
        }
        
        return false;
    }
    
    /**
     * 删除临时目录中的指定文件
     * 
     * @param num 业务编号
     * @param filename 文件名
     * @return 是否删除成功
     */
    public boolean deleteFile(String num, String filename) {
        if (num == null || num.trim().isEmpty() || filename == null || filename.isEmpty()) {
            return false;
        }
        
        try {
            Path tmpDir = getTmpDirectory(num);
            Path filePath = tmpDir.resolve(filename);
            
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("临时文件删除成功: num={}, filename={}", num, filename);
                return true;
            }
        } catch (Exception e) {
            log.error("删除临时文件失败: num={}, filename={}, error={}", num, filename, e.getMessage(), e);
        }
        
        return false;
    }
    
    /**
     * 列出临时目录中的所有文件
     * 
     * @param num 业务编号
     * @return 文件名数组，如果目录不存在返回空数组
     */
    public String[] listFiles(String num) {
        try {
            Path tmpDir = getTmpDirectory(num);
            
            if (Files.exists(tmpDir) && Files.isDirectory(tmpDir)) {
                File dir = tmpDir.toFile();
                String[] files = dir.list();
                return files != null ? files : new String[0];
            }
        } catch (Exception e) {
            log.error("列出临时文件失败: num={}, error={}", num, e.getMessage());
        }
        
        return new String[0];
    }
    
    /**
     * 创建临时目录
     * 
     * @param num 业务编号
     * @return 临时目录路径
     * @throws IOException 创建目录失败时抛出异常
     */
    private Path createTmpDirectory(String num) throws IOException {
        Path tmpDir = getTmpDirectory(num);
        
        if (!Files.exists(tmpDir)) {
            Files.createDirectories(tmpDir);
            log.info("创建临时目录: path={}", tmpDir);
        }
        
        return tmpDir;
    }
    
    /**
     * 获取临时目录路径
     * 
     * @param num 业务编号
     * @return 临时目录路径
     */
    private Path getTmpDirectory(String num) {
        // 判断操作系统，Windows 使用不同的路径
        String baseDir = isWindows() ? TMP_BASE_DIR_WIN : TMP_BASE_DIR;
        return Paths.get(baseDir, num);
    }
    
    /**
     * 判断是否为 Windows 系统
     * 
     * @return true 如果是 Windows 系统
     */
    private boolean isWindows() {
        String os = System.getProperty("os.name").toLowerCase();
        return os.contains("win");
    }
    
    /**
     * 递归删除目录及其内容
     * 
     * @param directory 要删除的目录
     */
    private void deleteDirectoryRecursively(File directory) {
        if (directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteDirectoryRecursively(file);
                }
            }
        }
        directory.delete();
    }
    
    /**
     * 获取不带扩展名的文件名
     * 
     * @param filename 原始文件名
     * @return 不带扩展名的文件名
     */
    private String getFileNameWithoutExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        return lastDotIndex > 0 ? filename.substring(0, lastDotIndex) : filename;
    }
    
    /**
     * 获取文件扩展名（包含点号）
     * 
     * @param filename 原始文件名
     * @return 文件扩展名，如 ".pdf"
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        return lastDotIndex > 0 ? filename.substring(lastDotIndex) : "";
    }
}
