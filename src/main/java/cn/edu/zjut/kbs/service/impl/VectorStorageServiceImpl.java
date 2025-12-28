package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.entity.VectorSection;
import cn.edu.zjut.kbs.repository.VectorSectionRepository;
import cn.edu.zjut.kbs.service.VectorStorageService;
import cn.edu.zjut.kbs.util.ChunkUtil;       // 新类名
import cn.edu.zjut.kbs.util.EmbeddingUtil;   // 新类名
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Slf4j // 引入日志对象 log
@Service
public class VectorStorageServiceImpl implements VectorStorageService {

    @Autowired
    private EmbeddingUtil embeddingUtil; // 注入新工具类

    @Autowired
    private VectorSectionRepository vectorSectionRepository;

    @Override
    @Transactional
    public void handleFileUpload(Long kbId, String fullText) {
        log.info("开始处理知识库入库任务，KB_ID: {}", kbId);

        // 1. 使用 ChunkUtil 切分
        List<String> chunks = ChunkUtil.split(fullText);
        log.info("文本切分完成，共计 {} 个片段，开始向量化...", chunks.size());

        int successCount = 0;
        for (int i = 0; i < chunks.size(); i++) {
            String textSegment = chunks.get(i);
            try {
                // 2. 使用 EmbeddingUtil 获取向量
                List<Double> vector = embeddingUtil.getEmbedding(textSegment);

                VectorSection section = new VectorSection();
                section.setKbId(kbId);
                section.setSegment(textSegment);
                section.setEmbedding(vector);
                section.setChunkIndex(i);
                section.setCreateTime(new Date());

                vectorSectionRepository.save(section);
                successCount++;

            } catch (Exception e) {
                // 记录具体是哪一段失败了，方便排查
                log.error("片段 [{}] 向量化或存储失败: {}", i, e.getMessage());
                // 生产环境通常选择 catch 异常并继续处理下一段，或者抛出异常回滚
            }
        }

        log.info("知识库入库任务结束，KB_ID: {}，成功插入: {}/{}", kbId, successCount, chunks.size());
    }
}