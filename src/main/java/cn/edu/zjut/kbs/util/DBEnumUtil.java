package cn.edu.zjut.kbs.util;

import cn.edu.zjut.kbs.enums.RoleEnum;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.postgresql.util.PGobject;

import java.sql.SQLException;

/**
 * PostgreSQL 自定义枚举类型转换器
 * 用于将 Java 枚举类型转换为 PostgreSQL 的 enum_role 类型
 */
@Converter
public class DBEnumUtil implements AttributeConverter<RoleEnum, Object> {

    @Override
    public Object convertToDatabaseColumn(RoleEnum attribute) {
        if (attribute == null) {
            return null;
        }
        try {
            // 创建 PostgreSQL 的 PGobject 来表示枚举类型
            PGobject pgObject = new PGobject();
            pgObject.setType("enum_role");
            pgObject.setValue(attribute.name());
            return pgObject;
        } catch (SQLException e) {
            throw new IllegalArgumentException("Error converting enum to PGobject", e);
        }
    }

    @Override
    public RoleEnum convertToEntityAttribute(Object dbData) {
        if (dbData == null) {
            return null;
        }
        return RoleEnum.valueOf(dbData.toString());
    }
}
