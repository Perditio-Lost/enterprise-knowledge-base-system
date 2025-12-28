package cn.edu.zjut.kbs.service;

import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.parser.pdf.PDFParser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Service
public class FileParsingService {

    public String parseFile(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        String extension = getFileExtension(fileName).toLowerCase();

        try {
            return switch (extension) {
                case "txt" -> parseTxtFile(file);
                case "pdf" -> parsePdfFile(file);
                case "doc" -> parseDocFile(file);
                case "docx" -> parseDocxFile(file);
                case "xls" -> parseXlsFile(file);
                case "xlsx" -> parseXlsxFile(file);
                case "ppt" -> parsePptFile(file);
                case "pptx" -> parsePptxFile(file);
                case "html", "htm" -> parseHtmlFile(file);
                case "xml" -> parseXmlFile(file);
                case "md" -> parseMdFile(file);
                default -> parseWithTika(file);
            };
        } catch (Exception e) {
            // 如果特定格式解析失败，尝试使用Tika通用解析
            return parseWithTika(file);
        }
    }

    private String parseWithTika(MultipartFile file) throws IOException {
        BodyContentHandler handler = new BodyContentHandler(-1); // -1表示无字符限制
        Metadata metadata = new Metadata();
        try (InputStream inputStream = file.getInputStream()) {
            Parser parser = new AutoDetectParser();
            parser.parse(inputStream, handler, metadata, new ParseContext());
        } catch (SAXException | TikaException e) {
            throw new IOException("文件解析失败: " + e.getMessage(), e);
        }
        return handler.toString();
    }

    private String parseTxtFile(MultipartFile file) throws IOException {
        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }

    private String parsePdfFile(MultipartFile file) throws IOException {
        BodyContentHandler handler = new BodyContentHandler(-1);
        Metadata metadata = new Metadata();
        try (InputStream inputStream = file.getInputStream()) {
            PDFParser parser = new PDFParser();
            parser.parse(inputStream, handler, metadata, new ParseContext());
        } catch (SAXException | TikaException e) {
            throw new IOException("PDF文件解析失败: " + e.getMessage(), e);
        }
        return handler.toString();
    }

    private String parseDocFile(MultipartFile file) throws IOException {
        return parseWithTika(file);
    }

    private String parseDocxFile(MultipartFile file) throws IOException {
        return parseWithTika(file);
    }

    private String parseXlsFile(MultipartFile file) throws IOException {
        return parseWithTika(file);
    }

    private String parseXlsxFile(MultipartFile file) throws IOException {
        return parseWithTika(file);
    }

    private String parsePptFile(MultipartFile file) throws IOException {
        return parseWithTika(file);
    }

    private String parsePptxFile(MultipartFile file) throws IOException {
        return parseWithTika(file);
    }

    private String parseHtmlFile(MultipartFile file) throws IOException {
        return parseWithTika(file);
    }

    private String parseXmlFile(MultipartFile file) throws IOException {
        return parseWithTika(file);
    }

    private String parseMdFile(MultipartFile file) throws IOException {
        return parseWithTika(file);
    }

    private String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return fileName.substring(lastDotIndex + 1);
        }
        return "";
    }
}