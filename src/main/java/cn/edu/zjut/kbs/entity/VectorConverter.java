package cn.edu.zjut.kbs.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 向量转换器
 * 作用：把 Java 的 List<Double> 转换成 数据库的 vector 字符串 "[1.1, 2.2, 3.3]"
 */
@Converter
public class VectorConverter implements AttributeConverter<List<Double>, String> {

    @Override
    public String convertToDatabaseColumn(List<Double> attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return null;
        }
        // 将 List 转为字符串格式: "[1.1,2.2,3.3]"
        return attribute.toString().replace(" ", "");
    }

    @Override
    public List<Double> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return new ArrayList<>();
        }
        // 将字符串 "[1.1,2.2,3.3]" 转回 List
        try {
            String[] content = dbData.replace("[", "").replace("]", "").split(",");
            return Arrays.stream(content)
                    .map(Double::parseDouble)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}