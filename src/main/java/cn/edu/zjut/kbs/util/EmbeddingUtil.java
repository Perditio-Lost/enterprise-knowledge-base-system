package cn.edu.zjut.kbs.util;

import com.alibaba.dashscope.embeddings.TextEmbedding;
import com.alibaba.dashscope.embeddings.TextEmbeddingParam;
import com.alibaba.dashscope.embeddings.TextEmbeddingResult;
import com.alibaba.dashscope.exception.NoApiKeyException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 向量化工具类 (Embedding Utility)
 * 作用：调用大模型将文本转换为向量
 */
@Slf4j
@Component
public class EmbeddingUtil {

    @Value("${embedding.api-key}")
    private String apiKey;

    public List<Double> getEmbedding(String text) {
        if (text == null || text.trim().isEmpty()) {
            return Collections.emptyList();
        }

        try {
            TextEmbeddingParam param = TextEmbeddingParam.builder()
                    .apiKey(apiKey)
                    .model(TextEmbedding.Models.TEXT_EMBEDDING_V2)
                    .texts(Collections.singletonList(text))
                    .build();

            TextEmbedding embedding = new TextEmbedding();
            TextEmbeddingResult result = embedding.call(param);

            return result.getOutput().getEmbeddings().get(0).getEmbedding();

        } catch (NoApiKeyException e) {
            log.error("AI API Key 未配置，请在 application.yml 中检查 ai.api-key");
            throw new RuntimeException("API Key Missing");
        } catch (Exception e) {
            // 使用占位符 {} 记录日志，更加规范
            log.error("AI 向量化接口调用失败，文本片段: [{}...]",
                    text.length() > 20 ? text.substring(0, 20) : text, e);
            throw new RuntimeException("Embedding API Error: " + e.getMessage());
        }
    }
}