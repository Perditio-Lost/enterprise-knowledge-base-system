package cn.edu.zjut.kbs.util;

import cn.edu.zjut.kbs.enums.RoleEnum;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class DBEnumUtil implements AttributeConverter<RoleEnum, String> {

    @Override
    public String convertToDatabaseColumn(RoleEnum attribute) {
        return attribute == null ? null : attribute.name();
    }

    @Override
    public RoleEnum convertToEntityAttribute(String dbData) {
        return dbData == null ? null : RoleEnum.valueOf(dbData);
    }
}
