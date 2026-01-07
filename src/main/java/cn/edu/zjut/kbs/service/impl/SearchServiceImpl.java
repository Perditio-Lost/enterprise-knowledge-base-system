package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.dto.SearchResult;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.KnowledgeContent;
import cn.edu.zjut.kbs.repository.AccountRepository;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.repository.KnowledgeContentRepository;
import cn.edu.zjut.kbs.service.SearchService;
import cn.edu.zjut.kbs.util.HanLPUtil;
import cn.edu.zjut.kbs.util.LuceneUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 搜索服务实现类
 */
@Slf4j
@Service
public class SearchServiceImpl implements SearchService {
    
    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Autowired
    private KnowledgeContentRepository knowledgeContentRepository;
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private LuceneUtil luceneUtil;
    
    @Override
    public List<SearchResult> search(String query) {
        try {
            log.info("开始搜索，查询: {}", query);
            
            // 检查Lucene索引是否健康
            if (!luceneUtil.isIndexHealthy()) {
                log.warn("Lucene索引不可用，返回空结果");
                return new ArrayList<>();
            }
            
            // 使用Lucene进行搜索
            List<LuceneUtil.SearchResult> luceneResults = luceneUtil.searchDocuments(query);
            
            log.info("Lucene搜索返回结果数量: {}", luceneResults.size());
            
            // 将Lucene搜索结果转换为DTO
            List<SearchResult> results = luceneResults.stream()
                .map(this::convertToSearchResultDTO)
                .collect(Collectors.toList());
                
            log.info("最终返回结果数量: {}", results.size());
            return results;
        } catch (Exception e) {
            log.error("搜索过程中发生错误: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<SearchResult> advancedSearch(String query, String tags, String dateRange) {
        try {
            List<SearchResult> results;
            
            // 处理参数中的 "undefined" 字符串
            String processedQuery = (query != null && !query.equals("undefined")) ? query : "";
            String processedTags = (tags != null && !tags.equals("undefined")) ? tags : "";
            String processedDateRange = (dateRange != null && !dateRange.equals("undefined")) ? dateRange : "";
            
            // 如果查询关键词为空但有标签，则直接从数据库按标签查询
            if ((processedQuery == null || processedQuery.trim().isEmpty()) && 
                (processedTags != null && !processedTags.trim().isEmpty())) {
                log.info("仅按标签搜索，标签: {}", processedTags);
                return searchByTagsInternal(processedTags);
            } else if ((processedQuery == null || processedQuery.trim().isEmpty()) && 
                       (processedTags == null || processedTags.trim().isEmpty())) {
                // 如果查询关键词和标签都为空，返回空结果
                log.info("查询关键词和标签都为空，返回空结果");
                return new ArrayList<>();
            } else {
                // 如果有查询关键词，则先用Lucene搜索，然后根据条件过滤结果
                results = search(processedQuery);
                
                // 根据条件进行过滤
                results = results.stream()
                    .filter(result -> filterByTags(result, processedTags))
                    .filter(result -> filterByDateRange(result, processedDateRange))
                    .collect(Collectors.toList());
            }
            
            return results;
        } catch (Exception e) {
            log.error("高级搜索过程中发生错误: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<SearchResult> searchByTags(String tags) {
        return searchByTagsInternal(tags);
    }
    
    /**
     * 仅根据标签搜索 - 内部实现方法
     */
    private List<SearchResult> searchByTagsInternal(String tags) {
        log.info("开始按标签搜索: {}", tags);
        
        // 将标签字符串分割为数组
        String[] tagArray = tags.split(",");
        for (int i = 0; i < tagArray.length; i++) {
            tagArray[i] = tagArray[i].trim();
        }
        
        // 从数据库中查询匹配标签的知识库（使用PostgreSQL的数组包含操作符）
        List<KnowledgeBase> kbList = knowledgeBaseRepository.findByTagsOverlap(tagArray);
        log.info("数据库按标签查询返回 {} 个结果", kbList.size());
        
        // 将KnowledgeBase转换为SearchResultDTO
        List<SearchResult> results = new ArrayList<>();
        for (KnowledgeBase kb : kbList) {
            SearchResult dto = new SearchResult();
            dto.setKbId(kb.getId());
            dto.setNum(kb.getNum());
            dto.setTitle(kb.getTitle());
            dto.setKeywords(kb.getKeywords());
            dto.setUploadedAt(kb.getUploadedAt().toString());
            dto.setViews(kb.getViews());
            dto.setFavorites(kb.getFavorites());
            
            // 设置标签
            if (kb.getTags() != null && kb.getTags().length > 0) {
                dto.setTags(String.join(",", kb.getTags()));
            }
            
            // 获取上传者用户名
            if (kb.getUploaderId() != null) {
                accountRepository.findById(kb.getUploaderId()).ifPresent(account -> {
                    dto.setUploader(account.getUsername());
                });
            }
            
            // 获取内容摘要
            KnowledgeContent content = knowledgeContentRepository.findById(kb.getId()).orElse(null);
            if (content != null) {
                String contentText = content.getContent();
                if (contentText != null && contentText.length() > 200) {
                    contentText = contentText.substring(0, 200) + "...";
                }
                dto.setContent(contentText);
            }
            
            results.add(dto);
        }
        
        log.info("按标签搜索转换完成，返回 {} 个结果", results.size());
        return results;
    }
    
    @Override
    public void rebuildIndex() {
        try {
            log.info("开始重建搜索索引");
            
            // 关闭当前的索引写入器
            luceneUtil.closeIndexWriter();
            
            // 删除现有的索引文件
            java.nio.file.Path indexPath = java.nio.file.Paths.get(System.getProperty("user.dir", "."), "data", "lucene", "index");
            if (java.nio.file.Files.exists(indexPath)) {
                java.nio.file.Files.walk(indexPath)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(path -> {
                        try {
                            java.nio.file.Files.deleteIfExists(path);
                        } catch (java.io.IOException ex) {
                            log.warn("删除索引文件失败: {}", path, ex);
                        }
                    });
            }
            
            // 重新初始化Lucene工具
            luceneUtil.initialize();
            
            // 获取所有知识库记录并重建索引
            List<KnowledgeBase> allKnowledgeBases = knowledgeBaseRepository.findAll();
            log.info("准备为 {} 个知识库记录重建索引", allKnowledgeBases.size());
            
            int indexedCount = 0;
            for (KnowledgeBase kb : allKnowledgeBases) {
                KnowledgeContent content = knowledgeContentRepository.findById(kb.getId()).orElse(null);
                if (content != null) {
                    try {
                        // 使用HanLP工具生成拼音和首字母缩写
                        String pinyin = HanLPUtil.generatePinyin(content.getContent());
                        String pinyinShort = HanLPUtil.generatePinyinFirstLetter(content.getContent());
                        
                        luceneUtil.addDocumentToIndex(
                            kb.getId(),
                            kb.getTitle(),
                            content.getContent(),
                            content.getContentCorrected(),
                            pinyin,
                            pinyinShort
                        );
                        indexedCount++;
                        
                        if (indexedCount % 100 == 0) {
                            log.info("已处理 {} 个知识库记录", indexedCount);
                        }
                    } catch (Exception e) {
                        log.error("为知识库记录 {} 添加索引时出错: {}", kb.getId(), e.getMessage(), e);
                    }
                }
            }
            
            log.info("重建索引完成，共处理 {} 个知识库记录", indexedCount);
        } catch (Exception e) {
            log.error("重建索引过程中发生错误: {}", e.getMessage(), e);
            throw new RuntimeException("重建索引失败", e);
        }
    }
    
    /**
     * 将Lucene搜索结果转换为DTO
     */
    private SearchResult convertToSearchResultDTO(LuceneUtil.SearchResult luceneResult) {
        log.debug("转换搜索结果，kbId: {}", luceneResult.getKbId());
        
        SearchResult dto = new SearchResult();
        
        // 从数据库获取知识库详细信息
        KnowledgeBase kb = knowledgeBaseRepository.findById(luceneResult.getKbId()).orElse(null);
        if (kb != null) {
            log.debug("找到知识库记录，ID: {}，标题: {}", kb.getId(), kb.getTitle());
            dto.setKbId(kb.getId());
            dto.setNum(kb.getNum());
            dto.setTitle(kb.getTitle());
            
            // 根据 uploaderId 获取用户名
            if (kb.getUploaderId() != null) {
                accountRepository.findById(kb.getUploaderId()).ifPresent(account -> {
                    dto.setUploader(account.getUsername());
                });
            }
            
            dto.setUploadedAt(kb.getUploadedAt().toString());
            dto.setKeywords(kb.getKeywords());
            dto.setViews(kb.getViews());
            dto.setFavorites(kb.getFavorites());
            
            // 设置标签
            if (kb.getTags() != null && kb.getTags().length > 0) {
                dto.setTags(String.join(",", kb.getTags()));
            }
        } else {
            log.warn("数据库中未找到知识库记录，kbId: {}", luceneResult.getKbId());
        }
        
        // 从数据库获取内容信息
        KnowledgeContent content = knowledgeContentRepository.findById(luceneResult.getKbId()).orElse(null);
        if (content != null) {
            log.debug("找到内容记录，kbId: {}，内容长度: {}", luceneResult.getKbId(), content.getContent() != null ? content.getContent().length() : 0);
            // 截取内容作为摘要
            String contentText = content.getContent();
            if (contentText != null && contentText.length() > 200) {
                contentText = contentText.substring(0, 200) + "...";
            }
            dto.setContent(contentText);
        } else {
            log.warn("数据库中未找到内容记录，kbId: {}，使用Lucene结果内容", luceneResult.getKbId());
            // 如果数据库中没有内容，则使用Lucene搜索结果的内容
            String contentText = luceneResult.getContent();
            if (contentText != null && contentText.length() > 200) {
                contentText = contentText.substring(0, 200) + "...";
            }
            dto.setContent(contentText);
        }
        
        return dto;
    }
    
    /**
     * 根据标签过滤 - 修正实现，使用tags字段而不是keywords字段
     */
    private boolean filterByTags(SearchResult result, String tags) {
        if (tags == null || tags.trim().isEmpty()) {
            return true;
        }
        
        // 将输入的标签字符串按逗号分割
        String[] inputTags = tags.split(",");
        
        // 检查结果中的标签是否包含所有输入的标签（AND逻辑）
        String resultTags = result.getTags();
        String resultKeywords = result.getKeywords();
        
        // 检查每一个输入标签是否在结果的标签或关键词中
        for (String inputTag : inputTags) {
            String trimmedInputTag = inputTag.trim();
            if (trimmedInputTag.isEmpty()) {
                continue;
            }
            
            boolean found = false;
            
            // 检查tags字段
            if (resultTags != null) {
                String[] resultTagArray = resultTags.split(",");
                for (String resultTag : resultTagArray) {
                    if (resultTag.trim().toLowerCase().contains(trimmedInputTag.toLowerCase())) {
                        found = true;
                        break;
                    }
                }
            }
            
            // 如果在tags中没找到，再检查keywords字段
            if (!found && resultKeywords != null) {
                String[] keywordArray = resultKeywords.split(",");
                for (String keyword : keywordArray) {
                    if (keyword.trim().toLowerCase().contains(trimmedInputTag.toLowerCase())) {
                        found = true;
                        break;
                    }
                }
            }
            
            // 如果任何一个标签没找到，返回false（AND逻辑）
            if (!found) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 根据日期范围过滤
     */
    private boolean filterByDateRange(SearchResult result, String dateRange) {
        if (dateRange == null || dateRange.trim().isEmpty() || dateRange.equals("undefined")) {
            return true;
        }
        
        try {
            // dateRange 是包含两个ISO日期字符串的数组表示，例如 ["2023-01-01T00:00:00.000Z", "2023-12-31T23:59:59.999Z"]
            // 首先解析日期范围字符串
            String[] dateRangeArray = dateRange.split(",");
            if (dateRangeArray.length < 2) {
                log.warn("日期范围格式不正确: {}", dateRange);
                return true; // 如果格式不正确，不过滤
            }
            
            String startDateStr = dateRangeArray[0].replace("[", "").replace("]", "").replace("\"", "").trim();
            String endDateStr = dateRangeArray[1].replace("[", "").replace("]", "").replace("\"", "").trim();
            
            java.time.LocalDateTime startDate = java.time.LocalDateTime.parse(startDateStr.replace("Z", "").replace("T", " ").substring(0, 19));
            java.time.LocalDateTime endDate = java.time.LocalDateTime.parse(endDateStr.replace("Z", "").replace("T", " ").substring(0, 19));
            java.time.LocalDateTime resultDate = java.time.LocalDateTime.parse(result.getUploadedAt().replace("Z", "").replace("T", " ").substring(0, 19));
            
            return !resultDate.isBefore(startDate) && !resultDate.isAfter(endDate);
        } catch (Exception e) {
            log.warn("日期范围过滤失败: {}", e.getMessage());
            return true; // 如果解析失败，不过滤
        }
    }
    
    /**
     * 根据文件类型过滤
     */
    private boolean filterByFileType(SearchResult result, String fileType) {
        if (fileType == null || fileType.trim().isEmpty()) {
            return true;
        }
        // 这里可以实现文件类型过滤逻辑
        // 目前简化处理，总是返回true
        return true;
    }
    
    /**
     * 根据部门过滤
     */
    private boolean filterByDepartment(SearchResult result, String department) {
        if (department == null || department.trim().isEmpty()) {
            return true;
        }
        // 这里可以实现部门过滤逻辑
        // 目前简化处理，总是返回true
        return true;
    }
}