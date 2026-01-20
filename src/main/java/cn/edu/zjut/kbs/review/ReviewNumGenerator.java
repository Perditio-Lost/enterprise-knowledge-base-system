package cn.edu.zjut.kbs.review;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

/**
 * 评论业务编号生成器
 * 格式: RV + yyyyMMdd + 8位随机字符
 */
@Component
public class ReviewNumGenerator {
    
    /**
     * 生成评论业务编号
     */
    public String generate() {
        String dateStr = LocalDate.now().toString().replace("-", "");
        String randomStr = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "RV" + dateStr + randomStr;
    }
}
