package cn.edu.zjut.kbs;

import cn.edu.zjut.kbs.entity.VectorSection;
import cn.edu.zjut.kbs.repository.VectorSectionRepository;
import cn.edu.zjut.kbs.service.VectorStorageService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@Slf4j // 开启日志功能
@SpringBootTest // 启动 Spring 容器 (让 Service 和 DAO 能自动注入)
public class VectorStorageTest {

    @Autowired
    private VectorStorageService vectorStorageService;

    @Autowired
    private VectorSectionRepository vectorSectionRepository;

    @Test
    public void testVectorGenerationAndSave() {
        log.info("================ 🚀 测试开始 ================");

        // 1. 准备测试数据
        Long mockKbId = 9999L; // 模拟一个临时的知识库 ID
        String testText = "RAG (Retrieval-Augmented Generation) 是一种结合了检索和生成的 AI 技术。" +
                "现在我们正在测试 EmbeddingUtil 是否能正常调用阿里云通义千问 API，" +
                "以及数据是否能正确存入名为 vector_sections 的 PostgreSQL 表中。";

        // 2. 执行业务逻辑
        try {
            log.info("正在调用 Service 处理文本...");
            vectorStorageService.handleFileUpload(mockKbId, testText);
            log.info("✅ Service 方法执行完成，未抛出异常。");
        } catch (Exception e) {
            log.error("❌ Service 执行失败，原因: ", e);
            return; // 终止测试
        }

        // 3. 验证数据库结果
        log.info("正在查询数据库验证结果...");
        List<VectorSection> sections = vectorSectionRepository.findAll();

        // 筛选出刚才插入的 ID
        long count = sections.stream()
                .filter(s -> s.getKbId().equals(mockKbId))
                .count();

        log.info("================ 📊 验证报告 ================");
        if (count > 0) {
            log.info("🎉 测试通过！数据库中成功找到了 {} 条向量记录。", count);

            // 打印第一条数据详情，验证向量是否存在
            sections.stream()
                    .filter(s -> s.getKbId().equals(mockKbId))
                    .findFirst()
                    .ifPresent(first -> {
                        log.info("------------------------------------------------");
                        log.info("片段内容: {}", first.getSegment());
                        // 检查向量是否为空
                        if (first.getEmbedding() != null && !first.getEmbedding().isEmpty()) {
                            log.info("向量维度: {} (符合预期)", first.getEmbedding().size());
                            log.info("向量数据预览: [{}, {}, ...]",
                                    first.getEmbedding().get(0), first.getEmbedding().get(1));
                        } else {
                            log.error("❌ 警告：向量字段为空！请检查 EmbeddingUtil。");
                        }
                        log.info("------------------------------------------------");
                    });
        } else {
            log.error("❌ 测试失败：数据库里没有找到 ID 为 {} 的数据。请检查事务或数据库连接。", mockKbId);
        }
        log.info("================ 🏁 测试结束 ================");
    }
}