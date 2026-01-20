package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.dto.knowledge.KnowledgeDetailRequest;
import cn.edu.zjut.kbs.dto.knowledge.KnowledgeUpdateRequest;
import cn.edu.zjut.kbs.entity.*;
import cn.edu.zjut.kbs.repository.*;
import cn.edu.zjut.kbs.service.KnowledgeManageService;
import cn.edu.zjut.kbs.service.VectorStorageService;
import cn.edu.zjut.kbs.util.FileParsingUtil;
import cn.edu.zjut.kbs.util.HanLPUtil;
import cn.edu.zjut.kbs.util.LuceneUtil;
import cn.edu.zjut.kbs.util.OssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class KnowledgeManageServiceImpl implements KnowledgeManageService {
    
    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Autowired
    private KnowledgeContentRepository knowledgeContentRepository;
    
    @Autowired
    private KnowledgeFileRepository knowledgeFileRepository;
    
    @Autowired
    private VectorSectionRepository vectorSectionRepository;
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private OssUtil ossUtil;
    
    @Autowired
    private LuceneUtil luceneUtil;
    
    @Autowired
    private VectorStorageService vectorStorageService;
    
    @Override
    public List<KnowledgeDetailRequest> getAllKnowledge() {
        List<KnowledgeBase> allKb = knowledgeBaseRepository.findAll();
        
        return allKb.stream().map(kb -> {
            KnowledgeDetailRequest dto = new KnowledgeDetailRequest();
            dto.setId(kb.getId());
            dto.setNum(kb.getNum());
            dto.setTitle(kb.getTitle());
            dto.setTags(kb.getTags());
            dto.setKeywords(kb.getKeywords());
            dto.setUploaderId(kb.getUploaderId());
            dto.setUploadedAt(kb.getUploadedAt());
            dto.setUpdatedAt(kb.getUpdatedAt());
            dto.setViews(kb.getViews());
            dto.setFavorites(kb.getFavorites());
            
            // 获取上传者用户名
            if (kb.getUploaderId() != null) {
                Account uploader = accountRepository.findById(kb.getUploaderId()).orElse(null);
                if (uploader != null) {
                    dto.setUploader(uploader.getUsername());
                }
            }
            
            // 获取文件URL列表
            List<KnowledgeFile> files = knowledgeFileRepository.findByKbId(kb.getId());
            if (files != null && !files.isEmpty()) {
                List<String> fileUrls = files.stream()
                        .map(KnowledgeFile::getFileUrl)
                        .collect(Collectors.toList());
                dto.setFileUrls(fileUrls);
            }
            
            return dto;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void updateKnowledge(KnowledgeUpdateRequest request, Integer userId) {
        log.info("开始更新知识: kbId={}, userId={}", request.getId(), userId);
        
        KnowledgeBase kb = knowledgeBaseRepository.findById(request.getId())
                .orElseThrow(() -> new IllegalArgumentException("知识不存在"));
        
        // 更新基本信息
        kb.setTitle(request.getTitle());
        kb.setTags(request.getTags());
        kb.setKeywords(request.getKeywords());
        kb.setUpdatedAt(OffsetDateTime.now());
        
        knowledgeBaseRepository.save(kb);
        
        // 获取内容用于更新索引和向量
        KnowledgeContent content = knowledgeContentRepository.findById(kb.getId()).orElse(null);
        if (content == null) {
            log.warn("知识内容不存在: kbId={}", kb.getId());
            return;
        }
        
        // 1. 更新Lucene索引
        try {
            luceneUtil.updateDocumentInIndex(
                    kb.getId(),
                    kb.getTitle(),
                    content.getContent(),
                    content.getContentCorrected(),
                    content.getContentPinyin(),
                    content.getContentPinyinShort()
            );
            log.info("Lucene索引更新成功: kbId={}", kb.getId());
        } catch (IOException e) {
            log.error("更新Lucene索引失败: kbId={}", kb.getId(), e);
            throw new RuntimeException("更新Lucene索引失败: " + e.getMessage(), e);
        }
        
        // 2. 更新向量存储：删除旧向量，重新生成新向量
        try {
            // 使用原生SQL删除，避免查询时的类型映射问题
            int deletedCount = vectorSectionRepository.deleteByKbId(kb.getId());
            log.info("已删除旧向量数据: kbId={}, 数量={}", kb.getId(), deletedCount);
            
            // 重新生成向量（使用纠错后的内容）
            vectorStorageService.handleFileUpload(kb.getId().longValue(), content.getContentCorrected());
            log.info("向量存储更新成功: kbId={}", kb.getId());
        } catch (Exception e) {
            log.error("更新向量存储失败: kbId={}", kb.getId(), e);
            throw new RuntimeException("更新向量存储失败: " + e.getMessage(), e);
        }
        
        log.info("知识更新成功（含索引和向量）: kbId={}", kb.getId());
    }
    
    @Override
    @Transactional
    public String updateFile(Integer kbId, String fileUrl, MultipartFile newFile) throws Exception {
        log.info("开始更新文件: kbId={}, fileUrl={}", kbId, fileUrl);
        
        // 1. 验证文件后缀
        String oldExtension = fileUrl.substring(fileUrl.lastIndexOf('.'));
        String newFileName = newFile.getOriginalFilename();
        String newExtension = newFileName.substring(newFileName.lastIndexOf('.'));
        
        if (!oldExtension.equalsIgnoreCase(newExtension)) {
            throw new IllegalArgumentException("文件后缀不匹配，请使用添加文件功能。原文件: " + oldExtension + ", 新文件: " + newExtension);
        }
        
        // 2. 提取OSS对象名并上传新文件（覆盖）
        String objectName = ossUtil.extractObjectName(fileUrl);
        String newUrl = ossUtil.uploadFileWithName(newFile, objectName);
        log.info("文件上传成功: kbId={}, newUrl={}", kbId, newUrl);
        
        // 3. 重新解析文件内容
        log.info("开始重新解析文件内容...");
        String content = FileParsingUtil.parseFile(newFile);
        log.info("文件解析完成，内容长度: {}", content.length());
        
        // 4. 使用HanLP处理文本：纠错 -> 生成拼音
        log.info("开始使用HanLP处理文本...");
        HanLPUtil.ProcessedText processedText = HanLPUtil.processText(content);
        log.info("HanLP文本处理完成");
        
        // 5. 更新 KnowledgeContent
        KnowledgeContent knowledgeContent = knowledgeContentRepository.findById(kbId)
                .orElseThrow(() -> new IllegalArgumentException("知识内容不存在"));
        
        knowledgeContent.setContent(content);
        knowledgeContent.setContentCorrected(processedText.getCorrectedText());
        knowledgeContent.setContentPinyin(processedText.getPinyin());
        knowledgeContent.setContentPinyinShort(processedText.getPinyinFirstLetter());
        knowledgeContentRepository.save(knowledgeContent);
        log.info("知识内容已更新: kbId={}", kbId);
        
        // 6. 更新 Lucene 索引
        try {
            KnowledgeBase kb = knowledgeBaseRepository.findById(kbId)
                    .orElseThrow(() -> new IllegalArgumentException("知识不存在"));
            
            luceneUtil.updateDocumentInIndex(
                    kbId,
                    kb.getTitle(),
                    content,
                    processedText.getCorrectedText(),
                    processedText.getPinyin(),
                    processedText.getPinyinFirstLetter()
            );
            log.info("Lucene索引更新成功: kbId={}", kbId);
        } catch (IOException e) {
            log.error("更新Lucene索引失败: kbId={}", kbId, e);
            throw new RuntimeException("更新Lucene索引失败: " + e.getMessage(), e);
        }
        
        // 7. 更新向量存储：删除旧向量，重新生成新向量
        try {
            // 删除旧的向量数据
            int deletedCount = vectorSectionRepository.deleteByKbId(kbId);
            log.info("已删除旧向量数据: kbId={}, 数量={}", kbId, deletedCount);
            
            // 重新生成向量（使用纠错后的内容）
            vectorStorageService.handleFileUpload(kbId.longValue(), processedText.getCorrectedText());
            log.info("向量存储更新成功: kbId={}", kbId);
        } catch (Exception e) {
            log.error("更新向量存储失败: kbId={}", kbId, e);
            throw new RuntimeException("更新向量存储失败: " + e.getMessage(), e);
        }
        
        log.info("文件更新完成（含内容、索引和向量）: kbId={}, newUrl={}", kbId, newUrl);
        return newUrl;
    }
    
    @Override
    @Transactional
    public String addFile(Integer kbId, MultipartFile file) throws Exception {
        log.info("开始添加文件: kbId={}", kbId);
        
        // 上传新文件到OSS
        String fileUrl = ossUtil.uploadFile(file, "file/");
        
        // 添加文件关联
        KnowledgeFile knowledgeFile = new KnowledgeFile();
        knowledgeFile.setKbId(kbId);
        knowledgeFile.setFileUrl(fileUrl);
        knowledgeFileRepository.save(knowledgeFile);
        
        log.info("文件添加成功: kbId={}, fileUrl={}", kbId, fileUrl);
        return fileUrl;
    }
    
    @Override
    @Transactional
    public void deleteKnowledge(Integer kbId) throws Exception {
        log.info("开始删除知识: kbId={}", kbId);
        
        // 1. 删除OSS文件
        List<KnowledgeFile> files = knowledgeFileRepository.findByKbId(kbId);
        for (KnowledgeFile file : files) {
            try {
                String objectName = ossUtil.extractObjectName(file.getFileUrl());
                ossUtil.deleteFile(objectName);
                log.info("OSS文件删除成功: {}", objectName);
            } catch (Exception e) {
                log.error("OSS文件删除失败: {}", file.getFileUrl(), e);
            }
        }
        
        // 2. 删除文件关联
        knowledgeFileRepository.deleteAll(files);
        
        // 3. 删除向量数据（使用原生SQL避免映射问题）
        int deletedVectorCount = vectorSectionRepository.deleteByKbId(kbId);
        if (deletedVectorCount > 0) {
            log.info("删除向量数据: kbId={}, count={}", kbId, deletedVectorCount);
        }
        
        // 4. 删除内容
        knowledgeContentRepository.deleteById(kbId);
        
        // 5. 删除Lucene索引
        try {
            luceneUtil.deleteDocumentFromIndex(kbId);
            log.info("Lucene索引删除成功: kbId={}", kbId);
        } catch (IOException e) {
            log.error("Lucene索引删除失败: kbId={}", kbId, e);
        }
        
        // 6. 删除知识库记录
        knowledgeBaseRepository.deleteById(kbId);
        
        log.info("知识删除成功: kbId={}", kbId);
    }
}
