package cn.edu.zjut.kbs.util;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.cn.smart.SmartChineseAnalyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Lucene索引和搜索工具类
 */
@Component
public class LuceneUtil {
    
    // 索引存储路径
    private static final Path INDEX_PATH = Paths.get(System.getProperty("user.dir"), "data", "lucene", "index");
    
    // Analyzer实例
    private final Analyzer analyzer = new SmartChineseAnalyzer();
    
    // IndexWriter实例
    private IndexWriter indexWriter;
    
    /**
     * 初始化索引写入器
     */
    public void initIndexWriter() throws IOException {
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
    }
    
    /**
     * 搜索文档
     * @param queryString 搜索查询字符串
     * @return 搜索结果列表
     */
    public List<SearchResult> searchDocuments(String queryString) throws IOException, ParseException {
        Directory directory = FSDirectory.open(INDEX_PATH);
        IndexReader indexReader = DirectoryReader.open(directory);
        IndexSearcher indexSearcher = new IndexSearcher(indexReader);
        
        // 使用多字段查询解析器，支持在多个字段中搜索
        String[] fields = {"title", "content", "content_corrected", "content_pinyin", "content_pinyin_short"};
        MultiFieldQueryParser parser = new MultiFieldQueryParser(fields, analyzer);
        Query query = parser.parse(queryString);
        
        // 执行搜索，返回前50个结果
        TopDocs topDocs = indexSearcher.search(query, 50);
        
        List<SearchResult> results = new ArrayList<>();
        for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
            Document doc = indexSearcher.doc(scoreDoc.doc);
            SearchResult result = new SearchResult(
                Integer.parseInt(doc.get("kb_id")),
                doc.get("title"),
                doc.get("content"),
                scoreDoc.score
            );
            results.add(result);
        }
        
        indexReader.close();
        directory.close();
        
        return results;
    }
    
    /**
     * 混合搜索（中文+拼音）
     * @param chineseQuery 中文查询
     * @param pinyinQuery 拼音查询
     * @return 搜索结果列表
     */
    public List<SearchResult> mixedSearch(String chineseQuery, String pinyinQuery) throws IOException, ParseException {
        Directory directory = FSDirectory.open(INDEX_PATH);
        IndexReader indexReader = DirectoryReader.open(directory);
        IndexSearcher indexSearcher = new IndexSearcher(indexReader);
        
        BooleanQuery.Builder booleanQueryBuilder = new BooleanQuery.Builder();
        
        // 添加中文查询
        if (chineseQuery != null && !chineseQuery.trim().isEmpty()) {
            QueryParser contentParser = new QueryParser("content_corrected", analyzer);
            Query chineseQueryObj = contentParser.parse(chineseQuery);
            booleanQueryBuilder.add(chineseQueryObj, BooleanClause.Occur.SHOULD);
        }
        
        // 添加拼音查询
        if (pinyinQuery != null && !pinyinQuery.trim().isEmpty()) {
            QueryParser pinyinParser = new QueryParser("content_pinyin", analyzer);
            Query pinyinQueryObj = pinyinParser.parse(pinyinQuery);
            booleanQueryBuilder.add(pinyinQueryObj, BooleanClause.Occur.SHOULD);
            
            // 添加首字母拼音查询
            QueryParser firstLetterParser = new QueryParser("content_pinyin_short", analyzer);
            Query firstLetterQueryObj = firstLetterParser.parse(pinyinQuery);
            booleanQueryBuilder.add(firstLetterQueryObj, BooleanClause.Occur.SHOULD);
        }
        
        Query query = booleanQueryBuilder.build();
        TopDocs topDocs = indexSearcher.search(query, 50);
        
        List<SearchResult> results = new ArrayList<>();
        for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
            Document doc = indexSearcher.doc(scoreDoc.doc);
            SearchResult result = new SearchResult(
                Integer.parseInt(doc.get("kb_id")),
                doc.get("title"),
                doc.get("content"),
                scoreDoc.score
            );
            results.add(result);
        }
        
        indexReader.close();
        directory.close();
        
        return results;
    }
    
    /**
     * 搜索结果类
     */
    public static class SearchResult {
        private Integer kbId;
        private String title;
        private String content;
        private float score;
        
        public SearchResult(Integer kbId, String title, String content, float score) {
            this.kbId = kbId;
            this.title = title;
            this.content = content;
            this.score = score;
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
        
        public float getScore() {
            return score;
        }
    }
}