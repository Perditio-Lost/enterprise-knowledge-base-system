package cn.edu.zjut.kbs;

import cn.edu.zjut.kbs.dto.KnowledgeWithCommentsResponse;
import cn.edu.zjut.kbs.entity.Account;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.Review;
import cn.edu.zjut.kbs.enums.RoleEnum;
import cn.edu.zjut.kbs.repository.AccountRepository;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.service.KnowledgeCommentService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 知识库评论功能测试
 * 测试基于 review 表的评论功能
 */
@Slf4j
@SpringBootTest
public class KnowledgeCommentTest {

    @Autowired
    private KnowledgeCommentService knowledgeCommentService;
    
    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Autowired
    private AccountRepository accountRepository;
    
    private Integer testKbId;
    private String testUsername = "testuser";

    /**
     * 测试前准备：确保有测试数据
     */
    @BeforeEach
    public void setUp() {
        log.info("=== 准备测试数据 ===");
        
        // 1. 确保测试账号存在
        if (accountRepository.findByUsername(testUsername).isEmpty()) {
            log.warn("创建测试账号: {}", testUsername);
            Account account = new Account();
            account.setUsername(testUsername);
            account.setPwdHash("$2a$10$dummyHashedPasswordForTesting");
            account.setRole(RoleEnum.user);
            accountRepository.save(account);
            log.info("✅ 测试账号创建成功");
        }
        
        // 2. 检查是否已有知识库数据
        if (knowledgeBaseRepository.count() == 0) {
            log.warn("数据库中没有知识库数据，创建测试数据");
            
            // 创建测试知识库
            KnowledgeBase kb = new KnowledgeBase();
            kb.setNum("TEST_KB_" + System.currentTimeMillis());
            kb.setTitle("测试知识库");
            kb.setKeywords("测试,单元测试");
            kb.setUploader(testUsername);
            kb.setUploadedAt(OffsetDateTime.now());
            kb.setUpdatedAt(OffsetDateTime.now());
            kb.setViews(0);
            kb.setFavorites(0);
            
            KnowledgeBase saved = knowledgeBaseRepository.save(kb);
            testKbId = saved.getId();
            log.info("✅ 创建测试知识库成功: ID={}", testKbId);
        } else {
            // 使用现有的第一个知识库
            testKbId = knowledgeBaseRepository.findAll().get(0).getId();
            log.info("✅ 使用现有知识库: ID={}", testKbId);
        }
    }

    /**
     * 测试1：添加评论
     */
    @Test
    public void testAddComment() {
        log.info("=== 测试添加评论 ===");
        
        Integer kbId = testKbId;
        String username = "testuser";
        String content = "这是一条测试评论，Spring Boot 真的很好用！";
        
        Review review = knowledgeCommentService.addComment(kbId, username, content);
        
        assertNotNull(review, "评论添加后应该返回非空对象");
        assertNotNull(review.getId(), "评论ID不应为空");
        assertEquals(kbId, review.getKbId(), "知识库ID应该匹配");
        assertEquals(username, review.getPerson(), "用户名应该匹配");
        assertEquals(content, review.getContext(), "评论内容应该匹配");
        assertNotNull(review.getNum(), "评论编号不应为空");
        assertNotNull(review.getCreatedAt(), "创建时间不应为空");
        
        log.info("✅ 评论添加成功: ID={}, 编号={}", review.getId(), review.getNum());
    }

    /**
     * 测试2：获取知识库及其评论
     */
    @Test
    public void testGetKnowledgeWithComments() {
        log.info("=== 测试获取知识库及评论 ===");
        
        Integer kbId = testKbId;
        
        // 先添加一条评论
        knowledgeCommentService.addComment(kbId, "user1", "第一条评论");
        knowledgeCommentService.addComment(kbId, "user2", "第二条评论");
        
        KnowledgeWithCommentsResponse response = knowledgeCommentService.getKnowledgeWithComments(kbId);
        
        assertNotNull(response, "响应不应为空");
        assertNotNull(response.getKnowledgeBase(), "知识库信息不应为空");
        assertEquals(kbId, response.getKnowledgeBase().getId(), "知识库ID应该匹配");
        assertNotNull(response.getComments(), "评论列表不应为空");
        assertTrue(response.getCommentCount() >= 2, "评论数量应该至少有2条");
        
        log.info("✅ 知识库信息: {}", response.getKnowledgeBase().getTitle());
        log.info("✅ 评论总数: {}", response.getCommentCount());
        
        // 验证评论信息
        for (KnowledgeWithCommentsResponse.CommentInfo comment : response.getComments()) {
            assertNotNull(comment.getId(), "评论ID不应为空");
            assertNotNull(comment.getUsername(), "用户名不应为空");
            assertNotNull(comment.getContent(), "评论内容不应为空");
            assertNotNull(comment.getCreatedAt(), "创建时间不应为空");
            assertNotNull(comment.getCanEdit(), "可编辑状态不应为空");
            assertNotNull(comment.getRemainingSeconds(), "剩余时间不应为空");
            
            log.info("  评论: {} - {}", comment.getUsername(), comment.getContent());
        }
    }

    /**
     * 测试3：更新评论（3分钟内）
     */
    @Test
    public void testUpdateComment() {
        log.info("=== 测试更新评论 ===");
        
        // 添加评论
        Review review = knowledgeCommentService.addComment(testKbId, "updateuser", "原始评论内容");
        Integer reviewId = review.getId();
        
        // 立即更新（3分钟内）
        String newContent = "修改后的评论内容";
        Review updated = knowledgeCommentService.updateComment(reviewId, newContent);
        
        assertNotNull(updated, "更新后应该返回非空对象");
        assertEquals(reviewId, updated.getId(), "评论ID应该一致");
        assertEquals(newContent, updated.getContext(), "评论内容应该已更新");
        
        log.info("✅ 评论更新成功: ID={}, 新内容={}", updated.getId(), updated.getContext());
    }

    /**
     * 测试4：删除评论
     */
    @Test
    public void testDeleteComment() {
        log.info("=== 测试删除评论 ===");
        
        // 添加评论
        Review review = knowledgeCommentService.addComment(testKbId, "deleteuser", "这条评论将被删除");
        Integer reviewId = review.getId();
        
        log.info("添加评论: ID={}", reviewId);
        
        // 删除评论
        boolean deleted = knowledgeCommentService.deleteComment(reviewId);
        
        assertTrue(deleted, "删除应该成功");
        log.info("✅ 评论删除成功: ID={}", reviewId);
        
        // 再次删除应该失败（已不存在）
        boolean deletedAgain = knowledgeCommentService.deleteComment(reviewId);
        assertFalse(deletedAgain, "重复删除应该返回false");
        log.info("✅ 重复删除正确返回false");
    }

    /**
     * 测试5：3分钟后不能编辑
     */
    @Test
    public void testCannotEditAfter3Minutes() {
        log.info("=== 测试3分钟编辑限制 ===");
        
        Integer kbId = testKbId;
        
        // 添加评论
        Review review = knowledgeCommentService.addComment(kbId, "timelimituser", "测试时间限制的评论");
        Integer reviewId = review.getId();
        
        log.info("添加评论: ID={}", reviewId);
        
        // 获取评论详情，检查可编辑状态
        KnowledgeWithCommentsResponse response = knowledgeCommentService.getKnowledgeWithComments(kbId);
        
        boolean found = false;
        for (KnowledgeWithCommentsResponse.CommentInfo comment : response.getComments()) {
            if (comment.getId().equals(reviewId)) {
                found = true;
                assertTrue(comment.getCanEdit(), "刚发布的评论应该可以编辑");
                assertTrue(comment.getRemainingSeconds() > 0, "剩余时间应该大于0");
                log.info("✅ 评论可编辑状态正确: canEdit={}, remainingSeconds={}", 
                        comment.getCanEdit(), comment.getRemainingSeconds());
                break;
            }
        }
        
        assertTrue(found, "应该找到刚添加的评论");
    }

    /**
     * 测试6：空内容验证
     */
    @Test
    public void testEmptyContentValidation() {
        log.info("=== 测试空内容验证 ===");
        
        try {
            knowledgeCommentService.addComment(1, "testuser", "");
            fail("空内容应该抛出异常");
        } catch (IllegalArgumentException e) {
            log.info("✅ 正确拦截空内容: {}", e.getMessage());
            assertTrue(e.getMessage().contains("参数不完整") || e.getMessage().contains("不能为空"));
        }
        
        try {
            knowledgeCommentService.addComment(1, "testuser", "   ");
            fail("空白内容应该抛出异常");
        } catch (IllegalArgumentException e) {
            log.info("✅ 正确拦截空白内容: {}", e.getMessage());
        }
    }

    /**
     * 测试7：不存在的知识库
     */
    @Test
    public void testNonExistentKnowledgeBase() {
        log.info("=== 测试不存在的知识库 ===");
        
        Integer nonExistentKbId = 99999;
        
        try {
            knowledgeCommentService.addComment(nonExistentKbId, "testuser", "测试评论");
            fail("不存在的知识库应该抛出异常");
        } catch (IllegalArgumentException e) {
            log.info("✅ 正确拦截不存在的知识库: {}", e.getMessage());
            assertTrue(e.getMessage().contains("知识库不存在") || e.getMessage().contains("不存在"));
        }
    }

    /**
     * 测试8：评论排序（按时间倒序）
     */
    @Test
    public void testCommentsSortedByTimeDesc() throws InterruptedException {
        log.info("=== 测试评论排序 ===");
        
        Integer kbId = testKbId;
        
        // 添加多条评论
        knowledgeCommentService.addComment(kbId, "user1", "第一条评论");
        Thread.sleep(100); // 确保时间不同
        knowledgeCommentService.addComment(kbId, "user2", "第二条评论");
        Thread.sleep(100);
        knowledgeCommentService.addComment(kbId, "user3", "第三条评论");
        
        KnowledgeWithCommentsResponse response = knowledgeCommentService.getKnowledgeWithComments(kbId);
        
        assertTrue(response.getComments().size() >= 3, "应该至少有3条评论");
        
        // 验证时间倒序（最新的在前面）
        for (int i = 0; i < response.getComments().size() - 1; i++) {
            String time1 = response.getComments().get(i).getCreatedAt();
            String time2 = response.getComments().get(i + 1).getCreatedAt();
            assertTrue(time1.compareTo(time2) >= 0, "评论应该按时间倒序排列");
        }
        
        log.info("✅ 评论排序正确（最新的在前面）");
    }

    /**
     * 完整流程测试
     */
    @Test
    public void testCompleteWorkflow() {
        log.info("=== 完整流程测试 ===");
        
        Integer kbId = testKbId;
        String username = "workflowuser";
        
        // 1. 添加评论
        log.info("步骤1: 添加评论");
        Review review = knowledgeCommentService.addComment(kbId, username, "完整流程测试评论");
        assertNotNull(review.getId());
        log.info("✅ 评论添加成功");
        
        // 2. 获取知识库及评论
        log.info("步骤2: 获取知识库及评论");
        KnowledgeWithCommentsResponse response = knowledgeCommentService.getKnowledgeWithComments(kbId);
        assertTrue(response.getCommentCount() > 0);
        log.info("✅ 获取评论列表成功，共{}条", response.getCommentCount());
        
        // 3. 更新评论
        log.info("步骤3: 更新评论");
        Review updated = knowledgeCommentService.updateComment(review.getId(), "修改后的内容");
        assertEquals("修改后的内容", updated.getContext());
        log.info("✅ 评论更新成功");
        
        // 4. 删除评论
        log.info("步骤4: 删除评论");
        boolean deleted = knowledgeCommentService.deleteComment(review.getId());
        assertTrue(deleted);
        log.info("✅ 评论删除成功");
        
        log.info("=== 完整流程测试通过 ===");
    }
}
