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
     * 实现 AI 问答所需的语义搜索方法
     * 修复报错：无法解析 'VectorStorageService' 中的方法 'search'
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
            List<VectorSection> results = vectorSectionRepository.findNearest(vectorStr, topK);

            log.info("----> [语义检索] 检索完成，共命中 {} 条相关知识片段", results.size());
            return results;
        } catch (Exception e) {
            log.error("❌ [语义检索] 发生异常: ", e);
            return new ArrayList<>();
        }
    }

    /**
     * 知识库文档入库逻辑
     * 逻辑：长文本 -> 自动分片 -> 批量向量化 -> 存入 PostgreSQL
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleFileUpload(Long kbId, String fullText) {
        log.info("====> [文档入库] 开始处理 KB_ID: {} 的文档内容", kbId);

        // 1. 文本切分：每 500 字切一个片，重叠 50 字以保持语境连续（简单版可不重叠）
        List<String> chunks = splitText(fullText, 500);
        log.info("----> [文档入库] 文本切分完成，共计 {} 个片段", chunks.size());

        int successCount = 0;
        for (int i = 0; i < chunks.size(); i++) {
            try {
                String content = chunks.get(i);

                // 2. 调用阿里云 Embedding 接口获取 1536 维向量
                List<Double> vector = embeddingUtil.getEmbedding(content);

                // 3. 构建实体并保存到数据库
                VectorSection section = new VectorSection();
                section.setKbId(kbId);
                section.setSegment(content);
                section.setEmbedding(vector); // 这里由 VectorConverter 自动处理 Java List -> DB Vector
                section.setChunkIndex(i);
                section.setCreateTime(new Date());

                vectorSectionRepository.save(section);
                successCount++;

                if (successCount % 10 == 0) {
                    log.info("----> [文档入库] 已处理 {}/{} 个片段...", successCount, chunks.size());
                }
            } catch (Exception e) {
                log.error("❌ [文档入库] 片段 [{}] 向量化失败: {}", i, e.getMessage());
            }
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