package com.novel.datainit;

import com.novel.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DataInitAndIntegrityTest extends BaseIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // ==================== 初始化 SQL 脚本语法正确性 ====================

    @Test
    @DisplayName("SQL脚本 - user表已创建且结构正确")
    void testUserTableStructure() {
        List<Map<String, Object>> columns = jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_KEY FROM INFORMATION_SCHEMA.COLUMNS " +
                        "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'user' ORDER BY ORDINAL_POSITION"
        );

        assertFalse(columns.isEmpty(), "user表应存在");

        List<String> columnNames = columns.stream()
                .map(c -> (String) c.get("COLUMN_NAME"))
                .toList();

        assertTrue(columnNames.contains("id"), "user表应包含id字段");
        assertTrue(columnNames.contains("username"), "user表应包含username字段");
        assertTrue(columnNames.contains("password"), "user表应包含password字段");
        assertTrue(columnNames.contains("role"), "user表应包含role字段");
        assertTrue(columnNames.contains("balance"), "user表应包含balance字段");
        assertTrue(columnNames.contains("status"), "user表应包含status字段");
    }

    @Test
    @DisplayName("SQL脚本 - novel表已创建且结构正确")
    void testNovelTableStructure() {
        List<Map<String, Object>> columns = jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME, DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS " +
                        "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'novel' ORDER BY ORDINAL_POSITION"
        );

        assertFalse(columns.isEmpty(), "novel表应存在");

        List<String> columnNames = columns.stream()
                .map(c -> (String) c.get("COLUMN_NAME"))
                .toList();

        assertTrue(columnNames.contains("id"));
        assertTrue(columnNames.contains("title"));
        assertTrue(columnNames.contains("author_id"));
        assertTrue(columnNames.contains("price"));
        assertTrue(columnNames.contains("status"));
        assertTrue(columnNames.contains("read_count"));
    }

    @Test
    @DisplayName("SQL脚本 - chapter表已创建且结构正确")
    void testChapterTableStructure() {
        List<Map<String, Object>> columns = jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS " +
                        "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'chapter' ORDER BY ORDINAL_POSITION"
        );

        assertFalse(columns.isEmpty());

        List<String> columnNames = columns.stream()
                .map(c -> (String) c.get("COLUMN_NAME"))
                .toList();

        assertTrue(columnNames.contains("id"));
        assertTrue(columnNames.contains("novel_id"));
        assertTrue(columnNames.contains("title"));
        assertTrue(columnNames.contains("chapter_order"));
        assertTrue(columnNames.contains("status"));
    }

    @Test
    @DisplayName("SQL脚本 - 所有核心表均已创建")
    void testAllCoreTablesCreated() {
        String[] expectedTables = {
                "user", "novel", "chapter", "category", "purchase", "order",
                "comment", "favorite", "reading_history", "recharge_package",
                "recharge", "author_apply", "news", "notification", "operation_log",
                "comment_like", "feedback", "feedback_log"
        };

        for (String tableName : expectedTables) {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES " +
                            "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?",
                    Integer.class, tableName
            );
            assertEquals(1, count, "表 " + tableName + " 应存在");
        }
    }

    @Test
    @DisplayName("SQL脚本 - 索引已正确创建")
    void testIndexesCreated() {
        List<Map<String, Object>> novelIndexes = jdbcTemplate.queryForList(
                "SELECT INDEX_NAME, COLUMN_NAME FROM INFORMATION_SCHEMA.STATISTICS " +
                        "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'novel'"
        );

        assertFalse(novelIndexes.isEmpty(), "novel表应有索引");

        List<String> indexNames = novelIndexes.stream()
                .map(idx -> (String) idx.get("INDEX_NAME"))
                .distinct()
                .toList();

        assertTrue(indexNames.contains("PRIMARY"), "novel表应有主键索引");
        assertTrue(indexNames.contains("idx_author_id"), "novel表应有author_id索引");
        assertTrue(indexNames.contains("idx_category"), "novel表应有category索引");
    }

    @Test
    @DisplayName("SQL脚本 - 唯一约束已创建")
    void testUniqueConstraintsCreated() {
        Integer userUsernameUnique = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS " +
                        "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'user' AND INDEX_NAME = 'uk_username'",
                Integer.class
        );
        assertTrue(userUsernameUnique > 0, "user表username应有唯一约束");

        Integer favoriteUnique = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS " +
                        "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'favorite' AND INDEX_NAME = 'uk_user_novel'",
                Integer.class
        );
        assertTrue(favoriteUnique > 0, "favorite表user_id+novel_id应有唯一约束");
    }

    // ==================== 种子数据完整性（外键约束逻辑验证） ====================

    @Test
    @DisplayName("种子数据 - 管理员用户已初始化")
    void testAdminUserSeeded() {
        Map<String, Object> admin = jdbcTemplate.queryForMap(
                "SELECT * FROM `user` WHERE role = 2 LIMIT 1"
        );

        assertNotNull(admin);
        assertEquals("admin", admin.get("username"));
        assertEquals(2, ((Number) admin.get("role")).intValue());
    }

    @Test
    @DisplayName("种子数据 - 作者用户已初始化")
    void testAuthorUserSeeded() {
        Map<String, Object> author = jdbcTemplate.queryForMap(
                "SELECT * FROM `user` WHERE role = 1 LIMIT 1"
        );

        assertNotNull(author);
        assertNotNull(author.get("pen_name"));
    }

    @Test
    @DisplayName("种子数据 - 分类数据已初始化")
    void testCategoriesSeeded() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM category WHERE status = 1", Integer.class
        );

        assertNotNull(count);
        assertTrue(count >= 3, "至少应有3个启用分类");
    }

    @Test
    @DisplayName("种子数据 - 小说数据已初始化")
    void testNovelsSeeded() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM novel", Integer.class
        );

        assertNotNull(count);
        assertTrue(count >= 2, "至少应有2条小说数据");
    }

    @Test
    @DisplayName("种子数据 - 章节数据已初始化")
    void testChaptersSeeded() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM chapter", Integer.class
        );

        assertNotNull(count);
        assertTrue(count >= 2, "至少应有2条章节数据");
    }

    @Test
    @DisplayName("种子数据 - 充值套餐已初始化")
    void testRechargePackagesSeeded() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM recharge_package WHERE status = 1", Integer.class
        );

        assertNotNull(count);
        assertTrue(count >= 1, "至少应有1个充值套餐");
    }

    @Test
    @DisplayName("外键约束 - 小说author_id必须指向有效用户")
    void testNovelAuthorIdIntegrity() {
        List<Map<String, Object>> orphans = jdbcTemplate.queryForList(
                "SELECT n.id, n.title, n.author_id FROM novel n " +
                        "LEFT JOIN `user` u ON n.author_id = u.id " +
                        "WHERE u.id IS NULL"
        );

        assertTrue(orphans.isEmpty(), "不应存在author_id指向无效用户的小说，孤儿数据: " + orphans);
    }

    @Test
    @DisplayName("外键约束 - 章节novel_id必须指向有效小说")
    void testChapterNovelIdIntegrity() {
        List<Map<String, Object>> orphans = jdbcTemplate.queryForList(
                "SELECT c.id, c.title, c.novel_id FROM chapter c " +
                        "LEFT JOIN novel n ON c.novel_id = n.id " +
                        "WHERE n.id IS NULL"
        );

        assertTrue(orphans.isEmpty(), "不应存在novel_id指向无效小说的章节，孤儿数据: " + orphans);
    }

    @Test
    @DisplayName("外键约束 - 购买记录user_id必须指向有效用户")
    void testPurchaseUserIdIntegrity() {
        List<Map<String, Object>> orphans = jdbcTemplate.queryForList(
                "SELECT p.id, p.order_no, p.user_id FROM purchase p " +
                        "LEFT JOIN `user` u ON p.user_id = u.id " +
                        "WHERE u.id IS NULL"
        );

        assertTrue(orphans.isEmpty(), "不应存在user_id指向无效用户的购买记录，孤儿数据: " + orphans);
    }

    @Test
    @DisplayName("外键约束 - 购买记录novel_id必须指向有效小说")
    void testPurchaseNovelIdIntegrity() {
        List<Map<String, Object>> orphans = jdbcTemplate.queryForList(
                "SELECT p.id, p.order_no, p.novel_id FROM purchase p " +
                        "LEFT JOIN novel n ON p.novel_id = n.id " +
                        "WHERE n.id IS NULL"
        );

        assertTrue(orphans.isEmpty(), "不应存在novel_id指向无效小说的购买记录，孤儿数据: " + orphans);
    }

    @Test
    @DisplayName("外键约束 - 购买记录chapter_id若非空必须指向有效章节")
    void testPurchaseChapterIdIntegrity() {
        List<Map<String, Object>> orphans = jdbcTemplate.queryForList(
                "SELECT p.id, p.order_no, p.chapter_id FROM purchase p " +
                        "LEFT JOIN chapter c ON p.chapter_id = c.id " +
                        "WHERE p.chapter_id IS NOT NULL AND c.id IS NULL"
        );

        assertTrue(orphans.isEmpty(), "非空chapter_id必须指向有效章节，孤儿数据: " + orphans);
    }

    @Test
    @DisplayName("外键约束 - 评论user_id和novel_id必须有效")
    void testCommentIntegrity() {
        List<Map<String, Object>> userOrphans = jdbcTemplate.queryForList(
                "SELECT c.id FROM comment c LEFT JOIN `user` u ON c.user_id = u.id WHERE u.id IS NULL"
        );
        assertTrue(userOrphans.isEmpty(), "评论的user_id必须有效");

        List<Map<String, Object>> novelOrphans = jdbcTemplate.queryForList(
                "SELECT c.id FROM comment c LEFT JOIN novel n ON c.novel_id = n.id WHERE n.id IS NULL"
        );
        assertTrue(novelOrphans.isEmpty(), "评论的novel_id必须有效");
    }

    @Test
    @DisplayName("外键约束 - 收藏user_id和novel_id必须有效")
    void testFavoriteIntegrity() {
        List<Map<String, Object>> userOrphans = jdbcTemplate.queryForList(
                "SELECT f.id FROM favorite f LEFT JOIN `user` u ON f.user_id = u.id WHERE u.id IS NULL"
        );
        assertTrue(userOrphans.isEmpty(), "收藏的user_id必须有效");

        List<Map<String, Object>> novelOrphans = jdbcTemplate.queryForList(
                "SELECT f.id FROM favorite f LEFT JOIN novel n ON f.novel_id = n.id WHERE n.id IS NULL"
        );
        assertTrue(novelOrphans.isEmpty(), "收藏的novel_id必须有效");
    }

    @Test
    @DisplayName("外键约束 - 阅读历史user_id和novel_id必须有效")
    void testReadingHistoryIntegrity() {
        List<Map<String, Object>> userOrphans = jdbcTemplate.queryForList(
                "SELECT rh.id FROM reading_history rh LEFT JOIN `user` u ON rh.user_id = u.id WHERE u.id IS NULL"
        );
        assertTrue(userOrphans.isEmpty(), "阅读历史的user_id必须有效");

        List<Map<String, Object>> novelOrphans = jdbcTemplate.queryForList(
                "SELECT rh.id FROM reading_history rh LEFT JOIN novel n ON rh.novel_id = n.id WHERE n.id IS NULL"
        );
        assertTrue(novelOrphans.isEmpty(), "阅读历史的novel_id必须有效");
    }

    @Test
    @DisplayName("数据一致性 - 小说chapter_count与实际章节数一致")
    void testNovelChapterCountConsistency() {
        List<Map<String, Object>> inconsistencies = jdbcTemplate.queryForList(
                "SELECT n.id, n.title, n.chapter_count, COUNT(c.id) AS actual_count " +
                        "FROM novel n LEFT JOIN chapter c ON n.id = c.novel_id " +
                        "GROUP BY n.id, n.title, n.chapter_count " +
                        "HAVING n.chapter_count != COUNT(c.id)"
        );

        assertTrue(inconsistencies.isEmpty(),
                "小说chapter_count应与实际章节数一致，不一致数据: " + inconsistencies);
    }

    @Test
    @DisplayName("数据一致性 - 用户余额非负")
    void testUserBalanceNonNegative() {
        List<Map<String, Object>> negativeBalances = jdbcTemplate.queryForList(
                "SELECT id, username, balance, recharge_balance, gift_balance " +
                        "FROM `user` WHERE balance < 0 OR recharge_balance < 0 OR gift_balance < 0"
        );

        assertTrue(negativeBalances.isEmpty(), "用户余额不应为负数，异常数据: " + negativeBalances);
    }

    @Test
    @DisplayName("数据一致性 - 小说价格非负")
    void testNovelPriceNonNegative() {
        List<Map<String, Object>> negativePrices = jdbcTemplate.queryForList(
                "SELECT id, title, price FROM novel WHERE price < 0"
        );

        assertTrue(negativePrices.isEmpty(), "小说价格不应为负数，异常数据: " + negativePrices);
    }

    @Test
    @DisplayName("数据一致性 - 订单金额非负")
    void testOrderAmountNonNegative() {
        List<Map<String, Object>> negativeAmounts = jdbcTemplate.queryForList(
                "SELECT id, order_no, total_amount, pay_amount FROM `order` " +
                        "WHERE total_amount < 0 OR pay_amount < 0"
        );

        assertTrue(negativeAmounts.isEmpty(), "订单金额不应为负数，异常数据: " + negativeAmounts);
    }

    @Test
    @DisplayName("数据完整性 - 收藏不重复（唯一约束）")
    void testFavoriteNoDuplicate() {
        Integer duplicateCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM (SELECT user_id, novel_id, COUNT(*) AS cnt " +
                        "FROM favorite GROUP BY user_id, novel_id HAVING cnt > 1) t",
                Integer.class
        );

        assertEquals(0, duplicateCount, "不应存在重复收藏记录");
    }
}
