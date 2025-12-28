package cn.edu.zjut.kbs;

import cn.edu.zjut.kbs.entity.FileDocument;
import cn.edu.zjut.kbs.service.FileDocumentService;
import cn.edu.zjut.kbs.util.RedisUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password="
})
class TestFileParsingAndRedis {

    @Autowired
    private FileDocumentService fileDocumentService;

    @Autowired
    private RedisUtil redisUtil;

    @Test
    void testFileParsingAndRedisStorage() throws Exception {
        // 创建一个模拟的文本文件
        String fileContent = "这是一份测试文档的内容。\n包含多行文本。\n用于测试文件解析和Redis存储功能。";
        MockMultipartFile file = new MockMultipartFile(
                "test.txt",
                "test.txt",
                "text/plain",
                fileContent.getBytes()
        );

        // 调用上传和解析方法
        FileDocument document = fileDocumentService.uploadAndParse(file, "testuser");

        // 验证数据库保存
        assertNotNull(document.getId());
        assertEquals("test.txt", document.getOriginalFilename());
        assertEquals("txt", document.getFileType());
        assertEquals("testuser", document.getUploadedBy());
        assertEquals(fileContent, document.getContent());

        // 验证Redis存储
        String redisKey = "file:doc:" + document.getId();
        String redisContent = redisUtil.get(redisKey);
        assertNotNull(redisContent, "Redis中应该存储了文档内容");
        assertEquals(fileContent, redisContent, "Redis中的内容应该与文档内容一致");

        System.out.println("文件解析和Redis存储测试通过！");
        System.out.println("文档ID: " + document.getId());
        System.out.println("Redis Key: " + redisKey);
        System.out.println("文档内容: " + document.getContent());
    }
}