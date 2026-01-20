package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.dto.knowledge.KnowledgeDetailRequest;
import cn.edu.zjut.kbs.dto.knowledge.KnowledgeUpdateRequest;
import cn.edu.zjut.kbs.service.KnowledgeManageService;
import cn.edu.zjut.kbs.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 知识管理控制器
 * 用于管理员管理知识库
 */
@Slf4j
@RestController
@RequestMapping("/api/knowledge-manage")
public class KnowledgeManageController {
    
    @Autowired
    private KnowledgeManageService knowledgeManageService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 获取所有知识列表
     */
    @GetMapping("/list")
    public Result<List<KnowledgeDetailRequest>> getAllKnowledge() {
        try {
            log.info("获取所有知识列表");
            List<KnowledgeDetailRequest> list = knowledgeManageService.getAllKnowledge();
            return Result.success(list);
        } catch (Exception e) {
            log.error("获取知识列表失败", e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新知识信息
     */
    @PostMapping("/update")
    public Result<Void> updateKnowledge(@RequestBody KnowledgeUpdateRequest request, HttpServletRequest httpRequest) {
        try {
            Integer userId = getUserIdFromToken(httpRequest);
            if (userId == null) {
                return Result.error("未登录");
            }
            
            log.info("更新知识: kbId={}, userId={}", request.getId(), userId);
            knowledgeManageService.updateKnowledge(request, userId);
            return Result.success(null, "更新成功");
        } catch (Exception e) {
            log.error("更新知识失败", e);
            return Result.error("更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新文件（覆盖）
     */
    @PostMapping("/update-file")
    public Result<String> updateFile(
            @RequestParam("kbId") Integer kbId,
            @RequestParam("fileUrl") String fileUrl,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest httpRequest) {
        try {
            Integer userId = getUserIdFromToken(httpRequest);
            if (userId == null) {
                return Result.error("未登录");
            }
            
            log.info("更新文件: kbId={}, fileUrl={}, userId={}", kbId, fileUrl, userId);
            String newUrl = knowledgeManageService.updateFile(kbId, fileUrl, file);
            return Result.success(newUrl, "文件更新成功");
        } catch (IllegalArgumentException e) {
            log.warn("文件更新失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("文件更新失败", e);
            return Result.error("文件更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 添加文件
     */
    @PostMapping("/add-file")
    public Result<String> addFile(
            @RequestParam("kbId") Integer kbId,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest httpRequest) {
        try {
            Integer userId = getUserIdFromToken(httpRequest);
            if (userId == null) {
                return Result.error("未登录");
            }
            
            log.info("添加文件: kbId={}, userId={}", kbId, userId);
            String fileUrl = knowledgeManageService.addFile(kbId, file);
            return Result.success(fileUrl, "文件添加成功");
        } catch (Exception e) {
            log.error("文件添加失败", e);
            return Result.error("文件添加失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除知识
     */
    @DeleteMapping("/delete/{kbId}")
    public Result<Void> deleteKnowledge(@PathVariable Integer kbId, HttpServletRequest httpRequest) {
        try {
            Integer userId = getUserIdFromToken(httpRequest);
            if (userId == null) {
                return Result.error("未登录");
            }
            
            log.info("删除知识: kbId={}, userId={}", kbId, userId);
            knowledgeManageService.deleteKnowledge(kbId);
            return Result.success(null, "删除成功");
        } catch (Exception e) {
            log.error("删除知识失败", e);
            return Result.error("删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 从Token中获取用户ID
     */
    private Integer getUserIdFromToken(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                return jwtUtil.getUserIdFromToken(token);
            }
            return null;
        } catch (Exception e) {
            log.warn("获取用户ID失败: {}", e.getMessage());
            return null;
        }
    }
}
