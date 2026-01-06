package cn.edu.zjut.kbs.util;

import com.hankcs.hanlp.HanLP;
import com.hankcs.hanlp.dictionary.py.Pinyin;
import com.hankcs.hanlp.seg.Segment;
import com.hankcs.hanlp.tokenizer.StandardTokenizer;

import java.util.List;
import java.util.stream.Collectors;

/**
 * HanLP工具类，用于文本处理、纠错和拼音生成
 */
public class HanLPUtil {
    /**
     * 对文本进行标准化处理
     * @param text 原始文本
     * @return 标准化后的文本
     */
    public static String correctedText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return text;
        }

        return text
            .replaceAll("\\s+", "")           // 统一空白字符
            .replaceAll("[\\u0000-\\u001F]", "") // 去除控制字符
            .trim();
    }
    
    /**
     * 生成文本的全拼
     * @param text 输入文本
     * @return 全拼字符串
     */
    public static String generatePinyin(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }
        
        try {
            List<Pinyin> pinyinList = HanLP.convertToPinyinList(text);
            StringBuilder fullPinyin = new StringBuilder();
            
            for (Pinyin pinyin : pinyinList) {
                if (pinyin != null && pinyin.getPinyinWithoutTone() != null) {
                    String pinyinStr = pinyin.getPinyinWithoutTone();
                    if (!pinyinStr.isEmpty()) {
                        fullPinyin.append(pinyinStr).append(" ");
                    }
                }
            }
            
            return fullPinyin.toString().trim();
        } catch (Exception e) {
            System.err.println("HanLP拼音生成失败: " + e.getMessage());
            return "";
        }
    }
    
    /**
     * 生成文本的首字母拼音
     * @param text 输入文本
     * @return 首字母拼音字符串
     */
    public static String generatePinyinFirstLetter(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }
        
        try {
            List<Pinyin> pinyinList = HanLP.convertToPinyinList(text);
            StringBuilder firstLetter = new StringBuilder();
            
            for (Pinyin pinyin : pinyinList) {
                if (pinyin != null && pinyin.getFirstChar() != '\0') {
                    firstLetter.append(pinyin.getFirstChar());
                }
            }
            
            return firstLetter.toString();
        } catch (Exception e) {
            System.err.println("HanLP首字母拼音生成失败: " + e.getMessage());
            return "";
        }
    }
    
    /**
     * 对文本进行分词
     * @param text 输入文本
     * @return 分词结果
     */
    public static List<String> segmentText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        
        try {
            List<com.hankcs.hanlp.seg.common.Term> terms = HanLP.segment(text);
            return terms.stream()
                .map(term -> term.word)
                .filter(word -> !word.trim().isEmpty())
                .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println("HanLP分词失败: " + e.getMessage());
            return java.util.Collections.emptyList();
        }
    }
    
    /**
     * 执行完整的文本处理流程：清洗 -> 生成拼音
     * @param text 原始文本
     * @return 包含原文、清洗后文本、全拼、首字母拼音的对象
     */
    public static ProcessedText processText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new ProcessedText(text, "", "", "");
        }
        
        // 1. 清洗文本
        String correctedText = correctedText(text);
        
        // 2. 生成全拼
        String pinyin = generatePinyin(correctedText);
        
        // 3. 生成首字母拼音
        String pinyinFirstLetter = generatePinyinFirstLetter(correctedText);

        return new ProcessedText(text, correctedText, pinyin, pinyinFirstLetter);
    }
    
    /**
     * 处理后的文本信息类
     */
    public static class ProcessedText {
        private String originalText;      // 原始文本
        private String correctedText;     // 纠错后文本
        private String pinyin;            // 全拼
        private String pinyinFirstLetter; // 首字母拼音
        
        public ProcessedText(String originalText, String correctedText, String pinyin, String pinyinFirstLetter) {
            this.originalText = originalText;
            this.correctedText = correctedText;
            this.pinyin = pinyin;
            this.pinyinFirstLetter = pinyinFirstLetter;
        }
        
        public String getOriginalText() {
            return originalText;
        }
        
        public String getCorrectedText() {
            return correctedText;
        }
        
        public String getPinyin() {
            return pinyin;
        }
        
        public String getPinyinFirstLetter() {
            return pinyinFirstLetter;
        }
    }
}