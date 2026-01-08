package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.entity.VectorSection;
import cn.edu.zjut.kbs.repository.VectorSectionRepository;
import cn.edu.zjut.kbs.service.VectorStorageService;
import cn.edu.zjut.kbs.util.EmbeddingUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 向量存储与检索服务实现类
 */
@Slf4j
@Service
public class VectorStorageServiceImpl implements VectorStorageService {

    @Autowired
    private EmbeddingUtil embeddingUtil;

    @Autowired
    private VectorSectionRepository vectorSectionRepository;

    /**
     * 实现 AI 问答所需的语义搜索方法（全局搜索）
     */
    @Override
    public List<VectorSection> search(String queryText, int topK) {
        log.info("====> [语义检索] 收到查询请求: '{}', 取前 {} 条记录", queryText, topK);

        try {
            // 1. 调用阿里云接口将查询文本转为向量
            List<Double> queryVector = embeddingUtil.getEmbedding(queryText);

            if (queryVector == null || queryVector.isEmpty()) {
                log.warn("❌ [语义检索] 无法生成查询向量，返回空结果");
                return new ArrayList<>();
            }

            // 2. 将向量转为符合 PostgreSQL vector 插件要求的格式: "[0.1, 0.2, ...]"
            String vectorStr = queryVector.toString();

            // 3. 调用 Repository 中的 nativeQuery 进行余弦距离检索
            List<Object[]> rawResults = vectorSectionRepository.findNearestRaw(vectorStr, topK);

            // 4. 手动构建 VectorSection 对象
            List<VectorSection> results = new ArrayList<>();
            for (Object[] row : rawResults) {
                VectorSection section = new VectorSection();
                section.setId(((Number) row[0]).longValue());
                section.setKbId(((Number) row[1]).intValue());
                section.setSegment((String) row[2]);
                section.setChunkIndex(((Number) row[3]).intValue());
                if (row[4] instanceof java.sql.Timestamp) {
                    section.setCreateTime(((java.sql.Timestamp) row[4]).toInstant());
                } else if (row[4] instanceof java.util.Date) {
                    section.setCreateTime(((java.util.Date) row[4]).toInstant());
                }
                results.add(section);
            }

            log.info("----> [语义检索] 检索完成，共命中 {} 条相关知识片段", results.size());
            return results;
        } catch (Exception e) {
            log.error("❌ [语义检索] 发生异常: ", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 按知识ID搜索（只搜索指定知识的内容）
     */
    @Override
    public List<VectorSection> searchByKbId(Integer kbId, String queryText, int topK) {
        log.info("====> [单文档检索] KB_ID: {}, 查询: '{}', 取前 {} 条记录", kbId, queryText, topK);

        try {
            // 1. 生成查询向量
            List<Double> queryVector = embeddingUtil.getEmbedding(queryText);

            if (queryVector == null || queryVector.isEmpty()) {
                log.warn("❌ [单文档检索] 无法生成查询向量，返回空结果");
                return new ArrayList<>();
            }

            String vectorStr = queryVector.toString();

            // 2. 调用按 kbId 过滤的检索方法
            List<Object[]> rawResults = vectorSectionRepository.findNearestByKbId(kbId, vectorStr, topK);

            // 3. 手动构建 VectorSection 对象
            List<VectorSection> results = new ArrayList<>();
            for (Object[] row : rawResults) {
                VectorSection section = new VectorSection();
                section.setId(((Number) row[0]).longValue());
                section.setKbId(((Number) row[1]).intValue());
                section.setSegment((String) row[2]);
                section.setChunkIndex(((Number) row[3]).intValue());
                if (row[4] instanceof java.sql.Timestamp) {
                    section.setCreateTime(((java.sql.Timestamp) row[4]).toInstant());
                } else if (row[4] instanceof java.util.Date) {
                    section.setCreateTime(((java.util.Date) row[4]).toInstant());
                }
                results.add(section);
            }

            log.info("----> [单文档检索] 检索完成，共命中 {} 条相关片段", results.size());
            return results;
        } catch (Exception e) {
            log.error("❌ [单文档检索] 发生异常: ", e);
            return new ArrayList<>();
        }
    }

    /**
     * 知识库文档入库逻辑
     * 逻辑：长文本 -> 自动分片 -> 批量向量化 -> 存入 PostgreSQL
     * 注意：此方法不加@Transactional，由调用方控制事务
     * 如果任何片段向量化失败，将抛出异常导致整个事务回滚
     */
    @Override
    public void handleFileUpload(Long kbId, String fullText) {
        log.info("====> [文档入库] 开始处理 KB_ID: {} 的文档内容", kbId);

        // 将 Long 类型的 kbId 转换为 Integer 以匹配数据库 SERIAL 类型
        Integer kbIdInt = kbId.intValue();
        log.debug("[文档入库] KB_ID 类型转换: Long {} -> Integer {}", kbId, kbIdInt);

        // 1. 文本切分：每 500 字切一个片，重叠 50 字以保持语境连续（简单版可不重叠）
        List<String> chunks = splitText(fullText, 500);
        log.info("----> [文档入库] 文本切分完成，共计 {} 个片段", chunks.size());

        int successCount = 0;
        List<String> failedChunks = new ArrayList<>();
        
        for (int i = 0; i < chunks.size(); i++) {
            try {
                String content = chunks.get(i);

                // 2. 调用阿里云 Embedding 接口获取 1536 维向量
                List<Double> vector = embeddingUtil.getEmbedding(content);
                
                // 详细日志：检查向量数据
                if (vector == null) {
                    log.error("[文档入库] 片段 [{}] 向量为 null", i);
                    throw new RuntimeException("Embedding 返回 null，片段索引: " + i);
                }
                log.debug("[文档入库] 片段 [{}] 向量维度: {}, 内容长度: {}", i, vector.size(), content.length());

                // 将 List<Double> 转换为 float[] 数组
                float[] vectorArray = new float[vector.size()];
                for (int j = 0; j < vector.size(); j++) {
                    vectorArray[j] = vector.get(j).floatValue();
                }

                // 3. 构建实体并保存到数据库
                VectorSection section = new VectorSection();
                section.setKbId(kbIdInt);
                section.setSegment(content);
                section.setEmbedding(vectorArray);  // 使用 float[]
                section.setChunkIndex(i);
                section.setCreateTime(java.time.Instant.now());  // 使用 Instant

                try {
                    vectorSectionRepository.save(section);
                    successCount++;
                } catch (Exception saveEx) {
                    log.error("[文档入库] 数据库保存失败 - 片段索引: {}, 向量维度: {}, 内容长度: {}, 详细错误: {}", 
                            i, vector.size(), content.length(), saveEx.getMessage(), saveEx);
                    throw saveEx;
                }

                if (successCount % 10 == 0) {
                    log.info("----> [文档入库] 已处理 {}/{} 个片段...", successCount, chunks.size());
                }
            } catch (Exception e) {
                log.error("❌ [文档入库] 片段 [{}] 向量化失败: {}", i, e.getMessage());
                failedChunks.add("片段" + i);
                // 不再吞掉异常，而是抛出以触发事务回滚
                throw new RuntimeException("向量化处理失败，片段索引: " + i + ", 错误: " + e.getMessage(), e);
            }
        }

        // 如果有失败的片段，抛出异常
        if (!failedChunks.isEmpty()) {
            String failedInfo = String.join(", ", failedChunks);
            throw new RuntimeException("向量化部分失败: " + failedInfo);
        }

        log.info("====> [文档入库] 处理结束，KB_ID: {}，成功入库: {}/{}", kbId, successCount, chunks.size());
    }

    /**
     * 辅助方法：将长文本按长度切分
     */
    private List<String> splitText(String text, int size) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isEmpty()) return chunks;

        // 简单的按固定字数切分逻辑
        for (int i = 0; i < text.length(); i += size) {
            int end = Math.min(text.length(), i + size);
            chunks.add(text.substring(i, end));
        }
        return chunks;
    }
}