package cn.edu.zjut.kbs.service;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.parser.microsoft.OfficeParser;
import org.apache.tika.parser.pdf.PDFParser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;

@Service
public class FileParsingService {
    private final Tika tika = new Tika();

    public String parseFile(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        String extension = getFileExtension(fileName).toLowerCase();

        try {
            switch (extension) {
                case "txt":
                    return parseTxtFile(file);
                case "pdf":
                    return parsePdfFile(file);
                case "doc":
                    return parseDocFile(file);
                case "docx":
                    return parseDocxFile(file);
                case "xls":
                    return parseXlsFile(file);
                case "xlsx":
                    return parseXlsxFile(file);
                case "ppt":
                    return parsePptFile(file);
                case "pptx":
                    return parsePptxFile(file);
                case "html":
                case "htm":
                    return parseHtmlFile(file);
                case "xml":
                    return parseXmlFile(file);
                case "md":
                    return parseMdFile(file);
                default:
                    // 使用Tika自动检测并解析
                    return parseWithTika(file);
            }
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
        return new String(file.getBytes(), "UTF-8");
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
        BodyContentHandler handler = new BodyContentHandler(-1);
        Metadata metadata = new Metadata();
        try (InputStream inputStream = file.getInputStream()) {
            OfficeParser parser = new OfficeParser();
            parser.parse(inputStream, handler, metadata, new ParseContext());
        } catch (SAXException | TikaException e) {
            throw new IOException("DOC文件解析失败: " + e.getMessage(), e);
        }
        return handler.toString();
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