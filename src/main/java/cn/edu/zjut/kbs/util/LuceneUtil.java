package cn.edu.zjut.kbs.util;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.cn.smart.SmartChineseAnalyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

/**
 * Lucene索引和搜索工具类
 */
@Component
@Slf4j
public class LuceneUtil {
    
    // 索引存储路径
    private static final Path INDEX_PATH = Paths.get(System.getProperty("user.dir", "."), "data", "lucene", "index");
    
    // Analyzer实例
    private final Analyzer analyzer = new SmartChineseAnalyzer();
    
    // IndexWriter实例
    private IndexWriter indexWriter;
    
    /**
     * 确保索引目录存在
     */
    private void ensureIndexDirectoryExists() {
        log.info("确保索引目录存在: {}", INDEX_PATH.toString());
        try {
            java.nio.file.Files.createDirectories(INDEX_PATH);
            log.info("索引目录已创建或已存在: {}", INDEX_PATH.toString());
        } catch (IOException e) {
            log.error("创建索引目录失败: {}", INDEX_PATH.toString(), e);
            throw new RuntimeException("创建索引目录失败: " + INDEX_PATH.toString(), e);
        }
    }

    @PostConstruct
    public void initialize() {
        try {
            ensureIndexDirectoryExists();
            initIndexWriter();
            log.info("Lucene索引初始化成功，路径: {}", INDEX_PATH.toString());
        } catch (Exception e) {
            log.error("初始化 Lucene 索引写入器失败: {}", e.getMessage(), e);
            // 如果初始化失败，尝试删除损坏的索引并重新创建
            try {
                log.info("尝试清理并重新创建索引目录...");
                java.nio.file.Files.walk(INDEX_PATH)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(path -> {
                        try {
                            java.nio.file.Files.deleteIfExists(path);
                        } catch (IOException ex) {
                            log.warn("删除文件失败: {}", path, ex);
                        }
                    });
                // 重新创建目录
                java.nio.file.Files.createDirectories(INDEX_PATH);
                initIndexWriter();
                log.info("重新创建索引成功");
            } catch (IOException ioException) {
                log.error("清理并重新创建索引也失败了: {}", ioException.getMessage(), ioException);
                throw new RuntimeException("初始化 Lucene 索引写入器失败", ioException);
            }
        }
    }

    @PreDestroy
    public void destroy() {
        try {
            closeIndexWriter();
        } catch (IOException e) {
            System.err.println("关闭 Lucene 索引写入器失败: " + e.getMessage());
        }
    }
    
    /**
     * 初始化索引写入器
     */
    public void initIndexWriter() throws IOException {
        // 确保目录存在
        java.nio.file.Files.createDirectories(INDEX_PATH);
        Directory directory = FSDirectory.open(INDEX_PATH);
        IndexWriterConfig config = new IndexWriterConfig(analyzer);
        config.setOpenMode(IndexWriterConfig.OpenMode.CREATE_OR_APPEND);
        this.indexWriter = new IndexWriter(directory, config);
    }
    
    /**
     * 关闭索引写入器
     */
    public void closeIndexWriter() throws IOException {
        if (indexWriter != null) {
            indexWriter.close();
        }
    }
    
    /**
     * 向索引中添加文档
     * @param kbId 知识库ID
     * @param title 标题
     * @param content 原始内容
     * @param correctedContent 纠错后内容
     * @param pinyinContent 拼音内容
     * @param pinyinFirstLetterContent 首字母拼音内容
     */
    public void addDocumentToIndex(Integer kbId, String title, String content, 
                                  String correctedContent, String pinyinContent, String pinyinFirstLetterContent) throws IOException {
        log.info("开始向Lucene索引添加文档，kbId: {}", kbId);
        if (indexWriter == null) {
            initIndexWriter();
        }
        
        Document doc = new Document();
        
        // 添加字段到文档
        doc.add(new StringField("kb_id", String.valueOf(kbId), Field.Store.YES));
        doc.add(new TextField("title", title, Field.Store.YES));
        doc.add(new TextField("content", content, Field.Store.YES));
        doc.add(new TextField("content_corrected", correctedContent, Field.Store.YES));
        doc.add(new TextField("content_pinyin", pinyinContent, Field.Store.YES));
        doc.add(new TextField("content_pinyin_short", pinyinFirstLetterContent, Field.Store.YES));
        
        indexWriter.addDocument(doc);
        indexWriter.commit();
        indexWriter.flush();
        log.info("成功向Lucene索引添加文档，kbId: {}", kbId);
    }
    
    /**
     * 更新索引中的文档
     * @param kbId 知识库ID
     * @param title 标题
     * @param content 原始内容
     * @param correctedContent 纠错后内容
     * @param pinyinContent 拼音内容
     * @param pinyinFirstLetterContent 首字母拼音内容
     */
    public void updateDocumentInIndex(Integer kbId, String title, String content, 
                                      String correctedContent, String pinyinContent, String pinyinFirstLetterContent) throws IOException {
        if (indexWriter == null) {
            initIndexWriter();
        }
        
        Document doc = new Document();
        
        // 添加字段到文档
        doc.add(new StringField("kb_id", String.valueOf(kbId), Field.Store.YES));
        doc.add(new TextField("title", title, Field.Store.YES));
        doc.add(new TextField("content", content, Field.Store.YES));
        doc.add(new TextField("content_corrected", correctedContent, Field.Store.YES));
        doc.add(new TextField("content_pinyin", pinyinContent, Field.Store.YES));
        doc.add(new TextField("content_pinyin_short", pinyinFirstLetterContent, Field.Store.YES));
        
        indexWriter.updateDocument(new Term("kb_id", String.valueOf(kbId)), doc);
        indexWriter.commit();
        indexWriter.flush();
    }
    
    /**
     * 从索引中删除文档
     * @param kbId 知识库ID
     */
    public void deleteDocumentFromIndex(Integer kbId) throws IOException {
        if (indexWriter == null) {
            initIndexWriter();
        }
        
        indexWriter.deleteDocuments(new Term("kb_id", String.valueOf(kbId)));
        indexWriter.commit();
        indexWriter.flush();
    }
    
    /**
     * 搜索文档
     * @param queryString 搜索查询字符串
     * @return 搜索结果列表
     */
    public List<SearchResult> searchDocuments(String queryString) throws IOException, ParseException {
        log.info("开始搜索，查询: {}", queryString);
        
        // 检查索引目录是否存在
        if (!java.nio.file.Files.exists(INDEX_PATH) || !java.nio.file.Files.isDirectory(INDEX_PATH)) {
            log.warn("索引目录不存在或不是目录: {}", INDEX_PATH.toString());
            return new ArrayList<>();
        }
        
        Directory directory;
        IndexReader indexReader;
        IndexSearcher indexSearcher;
        try {
            directory = FSDirectory.open(INDEX_PATH);
            indexReader = DirectoryReader.open(directory);
            indexSearcher = new IndexSearcher(indexReader);
        } catch (org.apache.lucene.index.CorruptIndexException e) {
            log.error("索引损坏，尝试修复: {}", e.getMessage());
            // 索引损坏时，删除现有索引并重新创建
            try {
                java.nio.file.Files.walk(INDEX_PATH)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(path -> {
                        try {
                            java.nio.file.Files.deleteIfExists(path);
                        } catch (IOException ex) {
                            log.warn("删除文件失败: {}", path, ex);
                        }
                    });
                java.nio.file.Files.createDirectories(INDEX_PATH);
                initIndexWriter();
            } catch (IOException ioException) {
                log.error("修复索引失败: {}", ioException.getMessage());
                return new ArrayList<>();
            }
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("搜索时发生错误: {}", e.getMessage(), e);
            return new ArrayList<>();
        }

        // 检查索引是否为空
        int numDocs = indexReader.numDocs();
        log.info("索引中的文档数量: {}", numDocs);
        
        if (numDocs == 0) {
            log.warn("索引中没有文档");
            indexReader.close();
            directory.close();
            return new ArrayList<>();
        }
        
        // 使用布尔查询，对每个字段使用相同的查询解析器
        BooleanQuery.Builder booleanQueryBuilder = new BooleanQuery.Builder();
        
        // 对每个字段分别构建查询
        String[] fields = {"title", "content", "content_corrected", "content_pinyin", "content_pinyin_short"};
        for (String field : fields) {
            // 统一使用SmartChineseAnalyzer来处理查询
            QueryParser parser = new QueryParser(field, analyzer);
            Query fieldQuery;
            try {
                fieldQuery = parser.parse(queryString);
                booleanQueryBuilder.add(fieldQuery, BooleanClause.Occur.SHOULD);
            } catch (ParseException e) {
                log.warn("查询解析失败，字段: {}, 查询: {}, 错误: {}", field, queryString, e.getMessage());
                // 如果查询解析失败，尝试使用通配符查询
                Query wildcardQuery = new WildcardQuery(new Term(field, "*" + queryString + "*"));
                booleanQueryBuilder.add(wildcardQuery, BooleanClause.Occur.SHOULD);
            }
        }
        
        Query query = booleanQueryBuilder.build();
        
        // 执行搜索，返回前50个结果
        TopDocs topDocs;
        try {
            topDocs = indexSearcher.search(query, 50);
        } catch (Exception e) {
            log.error("执行搜索时发生错误: {}", e.getMessage(), e);
            indexReader.close();
            directory.close();
            return new ArrayList<>();
        }
        log.info("Lucene搜索完成，找到 {} 个结果", topDocs.scoreDocs.length);
        
        List<SearchResult> results = new ArrayList<>();
        for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
            Document doc;
            try {
                doc = indexSearcher.storedFields().document(scoreDoc.doc);
            } catch (Exception e) {
                log.warn("获取文档时发生错误，文档ID: {}, 错误: {}", scoreDoc.doc, e.getMessage());
                continue;
            }
            SearchResult result = new SearchResult(
                Integer.parseInt(doc.get("kb_id")),
                doc.get("title"),
                doc.get("content")
            );
            results.add(result);
        }
        
        indexReader.close();
        directory.close();
        
        log.info("搜索完成，返回 {} 个结果", results.size());
        return results;
    }
    
    /**
     * 混合搜索（中文+拼音）
     * @param chineseQuery 中文查询
     * @param pinyinQuery 拼音查询
     * @return 搜索结果列表
     */
    public List<SearchResult> mixedSearch(String chineseQuery, String pinyinQuery) throws IOException, ParseException {
        log.info("开始混合搜索，中文查询: {}, 拼音查询: {}", chineseQuery, pinyinQuery);
        
        // 检查索引目录是否存在
        if (!java.nio.file.Files.exists(INDEX_PATH) || !java.nio.file.Files.isDirectory(INDEX_PATH)) {
            log.warn("索引目录不存在或不是目录: {}", INDEX_PATH.toString());
            return new ArrayList<>();
        }
        
        Directory directory;
        IndexReader indexReader;
        IndexSearcher indexSearcher;
        try {
            directory = FSDirectory.open(INDEX_PATH);
            indexReader = DirectoryReader.open(directory);
            indexSearcher = new IndexSearcher(indexReader);
        } catch (org.apache.lucene.index.CorruptIndexException e) {
            log.error("索引损坏，尝试修复: {}", e.getMessage());
            // 索引损坏时，删除现有索引并重新创建
            try {
                java.nio.file.Files.walk(INDEX_PATH)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(path -> {
                        try {
                            java.nio.file.Files.deleteIfExists(path);
                        } catch (IOException ex) {
                            log.warn("删除文件失败: {}", path, ex);
                        }
                    });
                java.nio.file.Files.createDirectories(INDEX_PATH);
                initIndexWriter();
            } catch (IOException ioException) {
                log.error("修复索引失败: {}", ioException.getMessage());
                return new ArrayList<>();
            }
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("混合搜索时发生错误: {}", e.getMessage(), e);
            return new ArrayList<>();
        }

        // 检查索引是否为空
        int numDocs = indexReader.numDocs();
        log.info("索引中的文档数量: {}", numDocs);
        
        if (numDocs == 0) {
            log.warn("索引中没有文档");
            indexReader.close();
            directory.close();
            return new ArrayList<>();
        }
        
        BooleanQuery.Builder booleanQueryBuilder = new BooleanQuery.Builder();
        
        // 添加中文查询
        if (chineseQuery != null && !chineseQuery.trim().isEmpty()) {
            QueryParser contentParser = new QueryParser("content_corrected", analyzer);
            Query chineseQueryObj;
            try {
                chineseQueryObj = contentParser.parse(chineseQuery);
                booleanQueryBuilder.add(chineseQueryObj, BooleanClause.Occur.SHOULD);
            } catch (ParseException e) {
                log.warn("中文查询解析失败: {}", e.getMessage());
                // 如果查询解析失败，尝试使用通配符查询
                Query wildcardQuery = new WildcardQuery(new Term("content_corrected", "*" + chineseQuery + "*"));
                booleanQueryBuilder.add(wildcardQuery, BooleanClause.Occur.SHOULD);
            }
        }
        
        // 添加拼音查询
        if (pinyinQuery != null && !pinyinQuery.trim().isEmpty()) {
            QueryParser pinyinParser = new QueryParser("content_pinyin", analyzer);
            Query pinyinQueryObj;
            try {
                pinyinQueryObj = pinyinParser.parse(pinyinQuery);
                booleanQueryBuilder.add(pinyinQueryObj, BooleanClause.Occur.SHOULD);
            } catch (ParseException e) {
                log.warn("拼音查询解析失败: {}", e.getMessage());
                // 如果查询解析失败，尝试使用通配符查询
                Query wildcardQuery = new WildcardQuery(new Term("content_pinyin", "*" + pinyinQuery + "*"));
                booleanQueryBuilder.add(wildcardQuery, BooleanClause.Occur.SHOULD);
            }
            
            // 添加首字母拼音查询
            try {
                QueryParser firstLetterParser = new QueryParser("content_pinyin_short", analyzer);
                Query firstLetterQueryObj = firstLetterParser.parse(pinyinQuery);
                booleanQueryBuilder.add(firstLetterQueryObj, BooleanClause.Occur.SHOULD);
            } catch (ParseException e) {
                log.warn("首字母拼音查询解析失败: {}", e.getMessage());
                // 如果查询解析失败，尝试使用通配符查询
                Query wildcardQuery = new WildcardQuery(new Term("content_pinyin_short", "*" + pinyinQuery + "*"));
                booleanQueryBuilder.add(wildcardQuery, BooleanClause.Occur.SHOULD);
            }
        }
        
        Query query = booleanQueryBuilder.build();
        TopDocs topDocs;
        try {
            topDocs = indexSearcher.search(query, 50);
        } catch (Exception e) {
            log.error("执行混合搜索时发生错误: {}", e.getMessage(), e);
            indexReader.close();
            directory.close();
            return new ArrayList<>();
        }
        
        List<SearchResult> results = new ArrayList<>();
        for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
            Document doc;
            try {
                doc = indexSearcher.storedFields().document(scoreDoc.doc);
            } catch (Exception e) {
                log.warn("获取文档时发生错误，文档ID: {}, 错误: {}", scoreDoc.doc, e.getMessage());
                continue;
            }
            SearchResult result = new SearchResult(
                Integer.parseInt(doc.get("kb_id")),
                doc.get("title"),
                doc.get("content")
            );
            results.add(result);
        }
        
        indexReader.close();
        directory.close();
        
        log.info("混合搜索完成，返回 {} 个结果", results.size());
        return results;
    }
    
    /**
     * 检查索引是否可用
     */
    public boolean isIndexHealthy() {
        try {
            if (!java.nio.file.Files.exists(INDEX_PATH) || !java.nio.file.Files.isDirectory(INDEX_PATH)) {
                return false;
            }
            Directory directory = FSDirectory.open(INDEX_PATH);
            IndexReader indexReader = DirectoryReader.open(directory);
            int numDocs = indexReader.numDocs();
            indexReader.close();
            directory.close();
            return true;
        } catch (Exception e) {
            log.warn("检查索引健康状态失败: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 搜索结果类
     */
    public static class SearchResult {
        private Integer kbId;
        private String title;
        private String content;
        private float score;
        
        public SearchResult(Integer kbId, String title, String content) {
            this.kbId = kbId;
            this.title = title;
            this.content = content;
        }
        
        public Integer getKbId() {
            return kbId;
        }
        
        public String getTitle() {
            return title;
        }
        
        public String getContent() {
            return content;
        }
    }
}