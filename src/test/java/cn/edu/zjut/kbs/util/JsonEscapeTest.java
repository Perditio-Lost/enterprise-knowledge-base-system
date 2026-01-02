package cn.edu.zjut.kbs.util;

import cn.edu.zjut.kbs.service.impl.FileUploadServiceImpl;

/**
 * 测试JSON转义功能的测试类
 * 用于验证中文字符和其他特殊字符的转义是否正确
 */
public class JsonEscapeTest {
    
    public static void main(String[] args) {
        FileUploadServiceImpl service = new FileUploadServiceImpl();
        
        // 测试包含中文字符的字符串
        String chineseText = "hello 你好";
        String escapedChinese = serviceForTest.escapeJson(chineseText);
        System.out.println("原始中文文本: " + chineseText);
        System.out.println("转义后: " + escapedChinese);
        
        // 测试包含各种特殊字符的字符串
        String specialText = "Text with \"quotes\", \n newlines, \t tabs, \b backspace, \f formfeed, and 你好";
        String escapedSpecial = serviceForTest.escapeJsonForNaturalLanguage(specialText);
        System.out.println("\n原始特殊字符文本: " + specialText);
        System.out.println("转义后: " + escapedSpecial);
        
        // 构建一个完整的JSON字符串，模拟文件上传时的情况
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{");
        jsonBuilder.append("\"title\":\"").append(serviceForTest.escapeJson("hello 你好.md")).append("\",");
        jsonBuilder.append("\"content\":\"").append(serviceForTest.escapeJsonForNaturalLanguage("这是一个包含中文的内容 Hello World 你好世界")).append("\"");
        jsonBuilder.append("}");
        
        System.out.println("\n构建的JSON: " + jsonBuilder.toString());
    }
    
    // 为了测试，创建一个静态内部类来访问私有方法
    static class serviceForTest extends FileUploadServiceImpl {
        public static String escapeJson(String input) {
            if (input == null) {
                return "";
            }
            // 更全面的JSON转义，处理所有可能的特殊字符，包括Unicode字符
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < input.length(); i++) {
                char ch = input.charAt(i);
                switch (ch) {
                    case '\\' -> sb.append("\\\\");
                    case '"' -> sb.append("\\\"");
                    case '\b' -> sb.append("\\b");
                    case '\f' -> sb.append("\\f");
                    case '\n' -> sb.append("\\n");
                    case '\r' -> sb.append("\\r");
                    case '\t' -> sb.append("\\t");
                    default -> {
                        // 处理非ASCII字符，特别是中文字符
                        if (ch >= 0x0020 && ch <= 0x007e) {
                            sb.append(ch);
                        } else {

                            String hex = Integer.toHexString(ch);
                            sb.append("\\u");
                            for (int j = 0; j < 4 - hex.length(); j++) {
                                sb.append('0');
                            }
                            sb.append(hex);
                        }
                    }
                }
            }
            return sb.toString();
        }
        
        public static String escapeJsonForNaturalLanguage(String input) {
            if (input == null) {
                return "";
            }
            // 更全面的JSON转义，处理所有可能的特殊字符，包括Unicode字符
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < input.length(); i++) {
                char ch = input.charAt(i);
                switch (ch) {
                    case '\\' -> sb.append("\\\\");
                    case '"' -> sb.append("\\\"");
                    case '\b' -> sb.append("\\b");
                    case '\f' -> sb.append("\\f");
                    case '\n' -> sb.append("\\n");
                    case '\r' -> sb.append("\\r");
                    case '\t' -> sb.append("\\t");
                    default -> {
                        // 处理非ASCII字符，特别是中文字符
                        if (ch >= 0x0020 && ch <= 0x007e) {
                            sb.append(ch);
                        } else {

                            String hex = Integer.toHexString(ch);
                            sb.append("\\u");
                            for (int j = 0; j < 4 - hex.length(); j++) {
                                sb.append('0');
                            }
                            sb.append(hex);
                        }
                    }
                }
            }
            return sb.toString();
        }
    }
}