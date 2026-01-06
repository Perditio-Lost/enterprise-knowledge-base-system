package cn.edu.zjut.kbs;

import cn.edu.zjut.kbs.entity.Review;
import cn.edu.zjut.kbs.repository.ReviewRepository;
import cn.edu.zjut.kbs.service.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Review 功能测试类
 * 测试评论的增删改查、列表、搜索功能
 * 
 * 注意：此测试使用 @Transactional 自动回滚，不会影响数据库
 * 测试前会自动创建必要的测试数据
 */
@SpringBootTest
@Transactional  // 测试后自动回滚，不影响数据库
public class ReviewTest {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    /**
     * 每个测试前执行：准备测试数据
     * 创建必要的 account 和 knowledge_base 记录以满足外键约束
     */
    @BeforeEach
    public void setUp() {
        try {
            // 创建测试用的账户（如果不存在）
            jdbcTemplate.execute(
                "INSERT INTO account (username, pwd_hash, role, created_at) " +
                "VALUES ('testuser', 'dummy_hash', 'user', NOW()) " +
                "ON CONFLICT (username) DO NOTHING"
            );
            jdbcTemplate.execute(
                "INSERT INTO account (username, pwd_hash, role, created_at) " +
                "VALUES ('user1', 'dummy_hash', 'user', NOW()) " +
                "ON CONFLICT (username) DO NOTHING"
            );
            jdbcTemplate.execute(
                "INSERT INTO account (username, pwd_hash, role, created_at) " +
                "VALUES ('user2', 'dummy_hash', 'user', NOW()) " +
                "ON CONFLICT (username) DO NOTHING"
            );
            jdbcTemplate.execute(
                "INSERT INTO account (username, pwd_hash, role, created_at) " +
                "VALUES ('user3', 'dummy_hash', 'user', NOW()) " +
                "ON CONFLICT (username) DO NOTHING"
            );
            jdbcTemplate.execute(
                "INSERT INTO account (username, pwd_hash, role, created_at) " +
                "VALUES ('user4', 'dummy_hash', 'user', NOW()) " +
                "ON CONFLICT (username) DO NOTHING"
            );
            jdbcTemplate.execute(
                "INSERT INTO account (username, pwd_hash, role, created_at) " +
                "VALUES ('张三', 'dummy_hash', 'user', NOW()) " +
                "ON CONFLICT (username) DO NOTHING"
            );
            jdbcTemplate.execute(
                "INSERT INTO account (username, pwd_hash, role, created_at) " +
                "VALUES ('李四', 'dummy_hash', 'user', NOW()) " +
                "ON CONFLICT (username) DO NOTHING"
            );
            jdbcTemplate.execute(
                "INSERT INTO account (username, pwd_hash, role, created_at) " +
                "VALUES ('张三丰', 'dummy_hash', 'user', NOW()) " +
                "ON CONFLICT (username) DO NOTHING"
            );
            jdbcTemplate.execute(
                "INSERT INTO account (username, pwd_hash, role, created_at) " +
                "VALUES ('workflow_user', 'dummy_hash', 'user', NOW()) " +
                "ON CONFLICT (username) DO NOTHING"
            );
            
            // 创建测试用的知识库（如果不存在）
            jdbcTemplate.execute(
                "INSERT INTO knowledge_base (id, num, title, uploaded_at, updated_at) " +
                "VALUES (1, 'KB001', '测试知识库1', NOW(), NOW()) " +
                "ON CONFLICT (id) DO NOTHING"
            );
            jdbcTemplate.execute(
                "INSERT INTO knowledge_base (id, num, title, uploaded_at, updated_at) " +
                "VALUES (2, 'KB002', '测试知识库2', NOW(), NOW()) " +
                "ON CONFLICT (id) DO NOTHING"
            );
            
            System.out.println("✓ 测试数据准备完成");
        } catch (Exception e) {
            System.out.println("⚠ 准备测试数据时出错: " + e.getMessage());
            System.out.println("提示：请检查数据库连接和表结构是否正确");
        }
    }

    @Test
    public void testAddReview() {
        System.out.println("========== 测试添加评论 ==========");
        
        // 添加评论
        Review review = reviewService.addReview(
                1, 
                "testuser", 
                "这是一条测试评论", 
                LocalDate.now()
        );
        
        assertNotNull(review);
        assertNotNull(review.getId());
        assertNotNull(review.getNum());
        assertEquals("testuser", review.getPerson());
        assertEquals("这是一条测试评论", review.getContext());
        
        System.out.println("评论添加成功:");
        System.out.println("  ID: " + review.getId());
        System.out.println("  业务编号: " + review.getNum());
        System.out.println("  评价人: " + review.getPerson());
        System.out.println("  内容: " + review.getContext());
        System.out.println("  评价日期: " + review.getReviewDate());
        System.out.println("  创建时间: " + review.getCreatedAt());
    }

    @Test
    public void testUpdateReview() {
        System.out.println("========== 测试更新评论 ==========");
        
        // 先添加一条评论
        Review review = reviewService.addReview(
                1, 
                "testuser", 
                "原始内容", 
                LocalDate.now()
        );
        System.out.println("原始评论ID: " + review.getId());
        System.out.println("原始内容: " + review.getContext());
        
        // 更新评论
        Review updated = reviewService.updateReview(
                review.getId(), 
                "更新后的内容", 
                LocalDate.now().plusDays(1)
        );
        
        assertNotNull(updated);
        assertEquals("更新后的内容", updated.getContext());
        
        System.out.println("更新成功:");
        System.out.println("  新内容: " + updated.getContext());
        System.out.println("  新评价日期: " + updated.getReviewDate());
    }

    @Test
    public void testDeleteReview() {
        System.out.println("========== 测试删除评论 ==========");
        
        // 先添加一条评论
        Review review = reviewService.addReview(
                1, 
                "testuser", 
                "待删除的评论", 
                LocalDate.now()
        );
        Integer reviewId = review.getId();
        System.out.println("添加评论ID: " + reviewId);
        
        // 删除评论
        boolean deleted = reviewService.deleteReview(reviewId);
        assertTrue(deleted);
        
        // 验证已删除
        assertFalse(reviewRepository.existsById(reviewId));
        System.out.println("删除成功，评论ID: " + reviewId);
    }

    @Test
    public void testListReviewsByKbId() {
        System.out.println("========== 测试按知识库ID查询评论列表 ==========");
        
        // 添加多条评论
        reviewService.addReview(1, "user1", "第一条评论", LocalDate.now());
        reviewService.addReview(1, "user2", "第二条评论", LocalDate.now());
        reviewService.addReview(1, "user3", "第三条评论", LocalDate.now());
        reviewService.addReview(2, "user4", "其他知识库的评论", LocalDate.now());
        
        // 查询知识库1的评论
        List<Review> reviews = reviewService.listReviewsByKbId(1);
        
        assertNotNull(reviews);
        assertTrue(reviews.size() >= 3);
        
        System.out.println("知识库1的评论数量: " + reviews.size());
        for (Review review : reviews) {
            System.out.println("  - " + review.getPerson() + ": " + review.getContext() 
                    + " (创建时间: " + review.getCreatedAt() + ")");
        }
        
        // 验证按时间倒序
        if (reviews.size() > 1) {
            for (int i = 0; i < reviews.size() - 1; i++) {
                assertTrue(reviews.get(i).getCreatedAt().isAfter(reviews.get(i + 1).getCreatedAt()) ||
                        reviews.get(i).getCreatedAt().isEqual(reviews.get(i + 1).getCreatedAt()));
            }
            System.out.println("✓ 评论按时间倒序排列正确");
        }
    }

    @Test
    public void testSearchReviewsByPerson() {
        System.out.println("========== 测试按评价人搜索 ==========");
        
        // 添加测试数据
        reviewService.addReview(1, "张三", "张三的评论", LocalDate.now());
        reviewService.addReview(1, "李四", "李四的评论", LocalDate.now());
        reviewService.addReview(1, "张三丰", "张三丰的评论", LocalDate.now());
        
        // 按评价人搜索
        List<Review> reviews = reviewService.searchReviews(1, "张", "person");
        
        assertNotNull(reviews);
        assertTrue(reviews.size() >= 2);
        
        System.out.println("搜索关键字'张'的结果数量: " + reviews.size());
        for (Review review : reviews) {
            System.out.println("  - " + review.getPerson() + ": " + review.getContext());
            assertTrue(review.getPerson().contains("张"));
        }
    }

    @Test
    public void testSearchReviewsByContext() {
        System.out.println("========== 测试按内容搜索 ==========");
        
        // 添加测试数据
        reviewService.addReview(1, "user1", "这个功能很好用", LocalDate.now());
        reviewService.addReview(1, "user2", "界面设计很美观", LocalDate.now());
        reviewService.addReview(1, "user3", "功能强大，性能优秀", LocalDate.now());
        
        // 按内容搜索
        List<Review> reviews = reviewService.searchReviews(1, "功能", "context");
        
        assertNotNull(reviews);
        assertTrue(reviews.size() >= 2);
        
        System.out.println("搜索关键字'功能'的结果数量: " + reviews.size());
        for (Review review : reviews) {
            System.out.println("  - " + review.getPerson() + ": " + review.getContext());
            assertTrue(review.getContext().contains("功能"));
        }
    }

    @Test
    public void testCountReviews() {
        System.out.println("========== 测试统计评论数 ==========");
        
        // 添加多条评论
        reviewService.addReview(1, "user1", "评论1", LocalDate.now());
        reviewService.addReview(1, "user2", "评论2", LocalDate.now());
        reviewService.addReview(1, "user3", "评论3", LocalDate.now());
        reviewService.addReview(2, "user4", "其他知识库", LocalDate.now());
        
        // 统计知识库1的评论数
        long count = reviewService.countReviews(1);
        
        assertTrue(count >= 3);
        System.out.println("知识库1的评论总数: " + count);
    }

    @Test
    public void testGetReviewByNum() {
        System.out.println("========== 测试根据业务编号查询 ==========");
        
        // 添加评论
        Review review = reviewService.addReview(
                1, 
                "testuser", 
                "测试业务编号查询", 
                LocalDate.now()
        );
        String num = review.getNum();
        System.out.println("生成的业务编号: " + num);
        
        // 根据业务编号查询
        Review found = reviewService.getReviewByNum(num);
        
        assertNotNull(found);
        assertEquals(review.getId(), found.getId());
        assertEquals(num, found.getNum());
        
        System.out.println("查询成功:");
        System.out.println("  ID: " + found.getId());
        System.out.println("  业务编号: " + found.getNum());
        System.out.println("  内容: " + found.getContext());
    }

    @Test
    public void testBusinessNumFormat() {
        System.out.println("========== 测试业务编号格式 ==========");
        
        // 添加评论
        Review review = reviewService.addReview(
                1, 
                "testuser", 
                "测试编号格式", 
                LocalDate.now()
        );
        
        String num = review.getNum();
        System.out.println("业务编号: " + num);
        
        // 验证格式：RV + yyyyMMdd + 8位随机字符
        assertTrue(num.startsWith("RV"));
        assertTrue(num.length() == 18); // RV(2) + 8位日期 + 8位随机
        System.out.println("✓ 业务编号格式正确");
    }

    @Test
    public void testReviewDateDefault() {
        System.out.println("========== 测试评价日期默认值 ==========");
        
        // 不指定评价日期
        Review review = reviewService.addReview(
                1, 
                "testuser", 
                "测试默认日期", 
                null
        );
        
        assertNotNull(review.getReviewDate());
        assertEquals(LocalDate.now(), review.getReviewDate());
        System.out.println("✓ 未指定日期时自动使用当前日期: " + review.getReviewDate());
    }

    @Test
    public void testInvalidInput() {
        System.out.println("========== 测试非法输入 ==========");
        
        // 测试空内容
        try {
            reviewService.addReview(1, "testuser", "", LocalDate.now());
            fail("应该抛出异常");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ 正确拒绝空内容: " + e.getMessage());
        }
        
        // 测试空评价人
        try {
            reviewService.addReview(1, null, "测试内容", LocalDate.now());
            fail("应该抛出异常");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ 正确拒绝空评价人: " + e.getMessage());
        }
        
        // 测试空知识库ID
        try {
            reviewService.addReview(null, "testuser", "测试内容", LocalDate.now());
            fail("应该抛出异常");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ 正确拒绝空知识库ID: " + e.getMessage());
        }
    }

    @Test
    public void testCompleteWorkflow() {
        System.out.println("========== 测试完整工作流程 ==========");
        
        // 1. 添加评论
        System.out.println("\n1. 添加评论...");
        Review review = reviewService.addReview(
                1, 
                "workflow_user", 
                "完整流程测试", 
                LocalDate.now()
        );
        System.out.println("   评论ID: " + review.getId() + ", 业务编号: " + review.getNum());
        
        // 2. 查询列表
        System.out.println("\n2. 查询评论列表...");
        List<Review> list1 = reviewService.listReviewsByKbId(1);
        System.out.println("   找到 " + list1.size() + " 条评论");
        
        // 3. 更新评论
        System.out.println("\n3. 更新评论...");
        Review updated = reviewService.updateReview(
                review.getId(), 
                "已更新的内容", 
                LocalDate.now().plusDays(1)
        );
        System.out.println("   更新成功: " + updated.getContext());
        
        // 4. 搜索评论
        System.out.println("\n4. 搜索评论...");
        List<Review> searchResult = reviewService.searchReviews(1, "更新", "context");
        System.out.println("   搜索到 " + searchResult.size() + " 条结果");
        
        // 5. 统计数量
        System.out.println("\n5. 统计评论数...");
        long count = reviewService.countReviews(1);
        System.out.println("   知识库1共有 " + count + " 条评论");
        
        // 6. 根据业务编号查询
        System.out.println("\n6. 根据业务编号查询...");
        Review byNum = reviewService.getReviewByNum(review.getNum());
        System.out.println("   查询成功: " + byNum.getNum());
        
        // 7. 删除评论
        System.out.println("\n7. 删除评论...");
        boolean deleted = reviewService.deleteReview(review.getId());
        assertTrue(deleted);
        System.out.println("   删除成功");
        
        System.out.println("\n✓ 完整工作流程测试通过！");
    }
}
