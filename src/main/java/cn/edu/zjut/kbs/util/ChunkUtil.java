package cn.edu.zjut.kbs.util;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * 文本切分工具类 (Chunking Utility)
 * 作用：将长文本切分为适合向量化的短片段 (Chunks)
 */
@Slf4j
public class ChunkUtil {

    private static final int CHUNK_SIZE = 500;
    private static final int OVERLAP_SIZE = 100;

    /**
     * 执行切分
     */
    public static List<String> split(String text) {
        List<String> chunks = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            log.warn("输入文本为空，跳过切分");
            return chunks;
        }

        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + CHUNK_SIZE, text.length());
            chunks.add(text.substring(start, end));

            if (end == text.length()) break;
            start = end - OVERLAP_SIZE;
        }

        // 记录调试日志
        log.debug("文本切分完成，原始长度: {}, 切分片段数: {}", text.length(), chunks.size());
        return chunks;
    }
}