package cn.edu.zjut.kbs.util;

import cn.edu.zjut.kbs.enums.RoleEnum;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * PostgreSQL 枚举类型转换器（纯 JDBC 方式）
 * 使用字符串类型与数据库交互，配合 @ColumnTransformer 实现类型转换
 */
@Converter
public class DBEnumUtil implements AttributeConverter<RoleEnum, String> {

    @Override
    public String convertToDatabaseColumn(RoleEnum attribute) {
        if (attribute == null) {
            return null;
        }
        // 返回枚举名称字符串（user/manager/root）
        return attribute.name();
    }

    @Override
    public RoleEnum convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        // 从字符串转换为枚举
        return RoleEnum.valueOf(dbData);
    }
}
