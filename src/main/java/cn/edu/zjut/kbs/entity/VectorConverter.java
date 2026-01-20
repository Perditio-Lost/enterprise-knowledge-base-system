package cn.edu.zjut.kbs.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 向量转换器
 * 作用：将 Java 的 List<Double> 与 PostgreSQL vector 类型互相转换
 * PostgreSQL vector 要求格式为 "[0.1,0.2,0.3,...]"（带方括号）
 */
@Slf4j
@Converter
public class VectorConverter implements AttributeConverter<List<Double>, String> {

    /**
     * Java -> 数据库
     * 将 List<Double> 转换为 PostgreSQL vector 格式: "[0.1,0.2,0.3]"
     */
    @Override
    public String convertToDatabaseColumn(List<Double> attribute) {
        if (attribute == null || attribute.isEmpty()) {
            log.warn("VectorConverter: 尝试转换 null 或空向量");
            return null;
        }
        // 将 List 转为 PostgreSQL vector 格式: "[0.1,0.2,0.3]"
        String result = attribute.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",", "[", "]"));  // 添加方括号
        log.debug("VectorConverter: 转换向量维度={}, 结果长度={}", attribute.size(), result.length());
        return result;
    }

    /**
     * 数据库 -> Java
     * 将 PostgreSQL vector 格式 "[0.1,0.2,0.3]" 转换为 List<Double>
     */
    @Override
    public List<Double> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            // 移除方括号后分割
            String cleaned = dbData.replace("[", "").replace("]", "").trim();
            if (cleaned.isEmpty()) {
                return new ArrayList<>();
            }
            String[] content = cleaned.split(",");
            return Arrays.stream(content)
                    .map(String::trim)
                    .map(Double::parseDouble)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("VectorConverter: 解析向量失败，数据: {}", dbData, e);
            return new ArrayList<>();
        }
    }
}
