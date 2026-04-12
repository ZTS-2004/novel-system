package com.novel.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.BaseIntegrationTest;
import com.novel.common.enums.StatusEnum;
import com.novel.entity.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JoinQueryAndPageTest extends BaseIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    // ==================== 多表 JOIN 关联查询 ====================

    @Test
    @DisplayName("关联查询 - 小说关联作者信息")
    void testNovelJoinAuthor() {
        String sql = "SELECT n.id, n.title, n.author_id, u.username AS author_username, u.avatar AS author_avatar " +
                "FROM novel n LEFT JOIN `user` u ON n.author_id = u.id WHERE n.id = ?";

        Map<String, Object> result = jdbcTemplate.queryForMap(sql, 1L);

        assertNotNull(result);
        assertEquals("斗破苍穹", result.get("title"));
        assertEquals("author1", result.get("author_username"));
        assertNotNull(result.get("author_avatar"));
    }

    @Test
    @DisplayName("关联查询 - 小说关联章节列表")
    void testNovelJoinChapters() {
        String sql = "SELECT n.id AS novel_id, n.title AS novel_title, c.id AS chapter_id, c.title AS chapter_title, c.chapter_order " +
                "FROM novel n LEFT JOIN chapter c ON n.id = c.novel_id " +
                "WHERE n.id = ? ORDER BY c.chapter_order";

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, 1L);

        assertNotNull(results);
        assertEquals(2, results.size());
        assertEquals("第一章 陨落的天才", results.get(0).get("chapter_title"));
        assertEquals("第二章 退婚风波", results.get(1).get("chapter_title"));
    }

    @Test
    @DisplayName("关联查询 - 用户购买记录关联小说和章节")
    void testPurchaseJoinNovelAndChapter() {
        String sql = "SELECT p.id AS purchase_id, p.order_no, p.amount, p.status, " +
                "n.title AS novel_title, c.title AS chapter_title " +
                "FROM purchase p " +
                "LEFT JOIN novel n ON p.novel_id = n.id " +
                "LEFT JOIN chapter c ON p.chapter_id = c.id " +
                "WHERE p.user_id = ?";

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, 3L);

        assertNotNull(results);
        assertEquals(2, results.size());
        results.forEach(r -> {
            assertNotNull(r.get("novel_title"));
            assertEquals("斗破苍穹", r.get("novel_title"));
        });
    }

    @Test
    @DisplayName("关联查询 - 评论关联用户和小说")
    void testCommentJoinUserAndNovel() {
        String sql = "SELECT c.id AS comment_id, c.content, c.like_count, " +
                "u.username, n.title AS novel_title " +
                "FROM comment c " +
                "LEFT JOIN `user` u ON c.user_id = u.id " +
                "LEFT JOIN novel n ON c.novel_id = n.id " +
                "WHERE c.novel_id = ? AND c.status = 1";

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, 1L);

        assertNotNull(results);
        assertFalse(results.isEmpty());
        results.forEach(r -> {
            assertNotNull(r.get("username"));
            assertNotNull(r.get("novel_title"));
        });
    }

    @Test
    @DisplayName("关联查询 - 用户收藏关联小说详情")
    void testFavoriteJoinNovel() {
        String sql = "SELECT f.id AS favorite_id, f.create_time AS favorite_time, " +
                "n.title, n.category, n.price, n.status " +
                "FROM favorite f " +
                "LEFT JOIN novel n ON f.novel_id = n.id " +
                "WHERE f.user_id = ?";

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, 3L);

        assertNotNull(results);
        assertEquals(2, results.size());
        results.forEach(r -> assertNotNull(r.get("title")));
    }

    @Test
    @DisplayName("关联查询 - 统计每个分类的小说数量")
    void testCategoryNovelCount() {
        String sql = "SELECT c.name AS category_name, COUNT(n.id) AS novel_count " +
                "FROM category c LEFT JOIN novel n ON c.name = n.category " +
                "GROUP BY c.id, c.name ORDER BY c.sort_order";

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);

        assertNotNull(results);
        assertFalse(results.isEmpty());
        results.forEach(r -> {
            assertNotNull(r.get("category_name"));
            assertNotNull(r.get("novel_count"));
        });
    }

    @Test
    @DisplayName("关联查询 - 作者小说统计（含总阅读量）")
    void testAuthorNovelStats() {
        String sql = "SELECT u.id AS author_id, u.pen_name, COUNT(n.id) AS novel_count, " +
                "COALESCE(SUM(n.read_count), 0) AS total_read_count " +
                "FROM `user` u LEFT JOIN novel n ON u.id = n.author_id " +
                "WHERE u.role = 1 GROUP BY u.id, u.pen_name";

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);

        assertNotNull(results);
        assertFalse(results.isEmpty());
        results.forEach(r -> {
            assertNotNull(r.get("pen_name"));
            assertTrue(((Number) r.get("novel_count")).longValue() >= 0);
        });
    }

    @Test
    @DisplayName("关联查询 - 阅读历史关联小说和章节")
    void testReadingHistoryJoinNovelChapter() {
        String sql = "SELECT rh.id, rh.progress, rh.chapter_order, " +
                "n.title AS novel_title, c.title AS chapter_title " +
                "FROM reading_history rh " +
                "LEFT JOIN novel n ON rh.novel_id = n.id " +
                "LEFT JOIN chapter c ON rh.chapter_id = c.id " +
                "WHERE rh.user_id = ? ORDER BY rh.update_time DESC";

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, 3L);

        assertNotNull(results);
        assertFalse(results.isEmpty());
        results.forEach(r -> assertNotNull(r.get("novel_title")));
    }

    // ==================== 分页查询 ====================

    @Test
    @DisplayName("分页查询 - 小说列表分页（第1页）")
    void testNovelPageFirstPage() {
        Page<Novel> page = new Page<>(1, 2);
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, StatusEnum.NOVEL_ONLINE);
        wrapper.orderByDesc(Novel::getCreateTime);

        Page<Novel> result = novelMapper.selectPage(page, wrapper);

        assertNotNull(result);
        assertEquals(1, result.getCurrent());
        assertEquals(2, result.getSize());
        assertTrue(result.getRecords().size() <= 2);
        assertTrue(result.getTotal() >= 0);
    }

    @Test
    @DisplayName("分页查询 - 小说列表分页（带分类筛选）")
    void testNovelPageWithCategory() {
        Page<Novel> page = new Page<>(1, 10);
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, StatusEnum.NOVEL_ONLINE);
        wrapper.eq(Novel::getCategory, "玄幻");
        wrapper.orderByDesc(Novel::getCreateTime);

        Page<Novel> result = novelMapper.selectPage(page, wrapper);

        assertNotNull(result);
        result.getRecords().forEach(n -> {
            assertEquals("玄幻", n.getCategory());
            assertEquals(StatusEnum.NOVEL_ONLINE, n.getStatus());
        });
    }

    @Test
    @DisplayName("分页查询 - 章节列表分页")
    void testChapterPage() {
        Page<Chapter> page = new Page<>(1, 10);
        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Chapter::getNovelId, 1L);
        wrapper.orderByAsc(Chapter::getChapterOrder);

        Page<Chapter> result = chapterMapper.selectPage(page, wrapper);

        assertNotNull(result);
        assertEquals(2, result.getTotal());
        assertEquals(2, result.getRecords().size());
    }

    @Test
    @DisplayName("分页查询 - 空结果分页")
    void testPageEmptyResult() {
        Page<Novel> page = new Page<>(1, 10);
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getCategory, "不存在的分类");

        Page<Novel> result = novelMapper.selectPage(page, wrapper);

        assertNotNull(result);
        assertEquals(0, result.getTotal());
        assertTrue(result.getRecords().isEmpty());
    }

    @Test
    @DisplayName("分页查询 - 超出总页数返回空列表")
    void testPageBeyondTotal() {
        Page<Novel> page = new Page<>(999, 10);
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();

        Page<Novel> result = novelMapper.selectPage(page, wrapper);

        assertNotNull(result);
        assertTrue(result.getRecords().isEmpty());
    }

    @Test
    @DisplayName("分页查询 - JDBC分页（LIMIT OFFSET）")
    void testJdbcPagination() {
        String sql = "SELECT * FROM novel WHERE status = ? ORDER BY create_time DESC LIMIT ? OFFSET ?";
        List<Map<String, Object>> page1 = jdbcTemplate.queryForList(sql, StatusEnum.NOVEL_ONLINE, 1, 0);
        List<Map<String, Object>> page2 = jdbcTemplate.queryForList(sql, StatusEnum.NOVEL_ONLINE, 1, 1);

        assertTrue(page1.size() <= 1);
        assertTrue(page2.size() <= 1);
        if (!page1.isEmpty() && !page2.isEmpty()) {
            assertNotEquals(page1.get(0).get("id"), page2.get(0).get("id"));
        }
    }

    // ==================== 事务回滚测试 ====================

    @Autowired
    private org.springframework.transaction.PlatformTransactionManager transactionManager;

    @Test
    @DisplayName("事务回滚 - 运行时异常导致回滚")
    void testTransactionRollbackOnRuntimeException() {
        Long novelId = 1L;
        BigDecimal originalPrice = novelMapper.selectById(novelId).getPrice();

        org.springframework.transaction.support.TransactionTemplate txTemplate =
                new org.springframework.transaction.support.TransactionTemplate(transactionManager);

        try {
            txTemplate.execute(status -> {
                Novel novel = novelMapper.selectById(novelId);
                novel.setPrice(new BigDecimal("99999.00"));
                novelMapper.updateById(novel);

                throw new RuntimeException("模拟业务异常");
            });
        } catch (RuntimeException ignored) {
        }

        Novel afterRollback = novelMapper.selectById(novelId);
        assertEquals(originalPrice, afterRollback.getPrice());
    }

    @Test
    @DisplayName("事务回滚 - 手动设置回滚")
    void testManualRollback() {
        Long userId = 3L;
        BigDecimal originalBalance = userMapper.selectById(userId).getBalance();

        org.springframework.transaction.support.TransactionTemplate txTemplate =
                new org.springframework.transaction.support.TransactionTemplate(transactionManager);

        txTemplate.execute(status -> {
            User user = userMapper.selectById(userId);
            user.setBalance(new BigDecimal("88888.00"));
            userMapper.updateById(user);

            status.setRollbackOnly();
            return null;
        });

        User afterRollback = userMapper.selectById(userId);
        assertEquals(originalBalance, afterRollback.getBalance());
    }

    @Test
    @DisplayName("事务回滚 - 正常提交不回滚")
    void testTransactionCommit() {
        Long userId = 3L;

        org.springframework.transaction.support.TransactionTemplate txTemplate =
                new org.springframework.transaction.support.TransactionTemplate(transactionManager);

        txTemplate.execute(status -> {
            User user = userMapper.selectById(userId);
            user.setSignature("事务提交测试签名");
            userMapper.updateById(user);
            return null;
        });

        User afterCommit = userMapper.selectById(userId);
        assertEquals("事务提交测试签名", afterCommit.getSignature());

        User resetUser = userMapper.selectById(userId);
        resetUser.setSignature(null);
        userMapper.updateById(resetUser);
    }

    @Test
    @DisplayName("事务回滚 - 多表操作回滚一致性")
    void testMultiTableRollbackConsistency() {
        Long novelId = 1L;
        int originalChapterCount = chapterMapper.selectList(
                new LambdaQueryWrapper<Chapter>().eq(Chapter::getNovelId, novelId)
        ).size();

        org.springframework.transaction.support.TransactionTemplate txTemplate =
                new org.springframework.transaction.support.TransactionTemplate(transactionManager);

        try {
            txTemplate.execute(status -> {
                Novel novel = novelMapper.selectById(novelId);
                novel.setReadCount(99999);
                novelMapper.updateById(novel);

                Chapter chapter = new Chapter();
                chapter.setNovelId(novelId);
                chapter.setTitle("事务测试章节");
                chapter.setChapterOrder(99);
                chapter.setWordCount(1000);
                chapter.setPrice(BigDecimal.ZERO);
                chapter.setIsFree(1);
                chapter.setStatus(StatusEnum.CHAPTER_APPROVED);
                chapterMapper.insert(chapter);

                throw new RuntimeException("模拟多表操作异常");
            });
        } catch (RuntimeException ignored) {
        }

        Novel novelAfter = novelMapper.selectById(novelId);
        assertNotEquals(99999, novelAfter.getReadCount());

        int chapterCountAfter = chapterMapper.selectList(
                new LambdaQueryWrapper<Chapter>().eq(Chapter::getNovelId, novelId)
        ).size();
        assertEquals(originalChapterCount, chapterCountAfter);
    }

    @Test
    @DisplayName("事务回滚 - 并发修改数据一致性（乐观锁场景）")
    void testConcurrentModificationConsistency() throws InterruptedException {
        Long novelId = 1L;
        Novel original = novelMapper.selectById(novelId);
        int originalReadCount = original.getReadCount();

        Thread t1 = new Thread(() -> {
            org.springframework.transaction.support.TransactionTemplate txTemplate =
                    new org.springframework.transaction.support.TransactionTemplate(transactionManager);
            txTemplate.execute(status -> {
                Novel novel = novelMapper.selectById(novelId);
                novel.setReadCount(novel.getReadCount() + 100);
                novelMapper.updateById(novel);
                return null;
            });
        });

        Thread t2 = new Thread(() -> {
            org.springframework.transaction.support.TransactionTemplate txTemplate =
                    new org.springframework.transaction.support.TransactionTemplate(transactionManager);
            txTemplate.execute(status -> {
                Novel novel = novelMapper.selectById(novelId);
                novel.setReadCount(novel.getReadCount() + 200);
                novelMapper.updateById(novel);
                return null;
            });
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        Novel afterConcurrent = novelMapper.selectById(novelId);
        assertTrue(afterConcurrent.getReadCount() >= originalReadCount + 200);

        Novel reset = novelMapper.selectById(novelId);
        reset.setReadCount(originalReadCount);
        novelMapper.updateById(reset);
    }
}
