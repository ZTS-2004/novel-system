package com.novel.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.BaseIntegrationTest;
import com.novel.common.enums.StatusEnum;
import com.novel.entity.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MapperCrudTest extends BaseIntegrationTest {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private ReadingHistoryMapper readingHistoryMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private RechargePackageMapper rechargePackageMapper;

    // ==================== UserMapper CRUD ====================

    @Test
    @DisplayName("UserMapper - 插入用户")
    void testUserInsert() {
        User user = new User();
        user.setUsername("testuser_crud");
        user.setPassword("hashed_password");
        user.setRole(0);
        user.setBalance(BigDecimal.ZERO);
        user.setRechargeBalance(BigDecimal.ZERO);
        user.setGiftBalance(BigDecimal.ZERO);
        user.setStatus(1);

        int rows = userMapper.insert(user);
        assertEquals(1, rows);
        assertNotNull(user.getId());
        assertTrue(user.getId() > 0);

        User fetched = userMapper.selectById(user.getId());
        assertNotNull(fetched);
        assertEquals("testuser_crud", fetched.getUsername());
        assertEquals(0, fetched.getRole());
        assertEquals(BigDecimal.ZERO, fetched.getBalance());
    }

    @Test
    @DisplayName("UserMapper - 根据ID查询用户")
    void testUserSelectById() {
        User user = userMapper.selectById(1L);
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals(2, user.getRole());
    }

    @Test
    @DisplayName("UserMapper - 更新用户")
    void testUserUpdate() {
        User user = userMapper.selectById(3L);
        assertNotNull(user);
        BigDecimal newBalance = new BigDecimal("99.99");
        user.setBalance(newBalance);
        user.setPenName("测试笔名");

        int rows = userMapper.updateById(user);
        assertEquals(1, rows);

        User updated = userMapper.selectById(3L);
        assertEquals(newBalance, updated.getBalance());
        assertEquals("测试笔名", updated.getPenName());
    }

    @Test
    @DisplayName("UserMapper - 条件查询用户")
    void testUserSelectByCondition() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRole, 1);
        List<User> authors = userMapper.selectList(wrapper);

        assertNotNull(authors);
        assertFalse(authors.isEmpty());
        authors.forEach(u -> assertEquals(1, u.getRole()));
    }

    @Test
    @DisplayName("UserMapper - 删除用户")
    void testUserDelete() {
        User user = new User();
        user.setUsername("to_be_deleted");
        user.setPassword("password");
        user.setRole(0);
        user.setBalance(BigDecimal.ZERO);
        user.setRechargeBalance(BigDecimal.ZERO);
        user.setGiftBalance(BigDecimal.ZERO);
        user.setStatus(1);
        userMapper.insert(user);
        Long userId = user.getId();

        int rows = userMapper.deleteById(userId);
        assertEquals(1, rows);
        assertNull(userMapper.selectById(userId));
    }

    // ==================== NovelMapper CRUD ====================

    @Test
    @DisplayName("NovelMapper - 插入小说")
    void testNovelInsert() {
        Novel novel = new Novel();
        novel.setTitle("测试小说CRUD");
        novel.setCategory("玄幻");
        novel.setAuthorId(2L);
        novel.setAuthorName("天蚕土豆");
        novel.setPrice(new BigDecimal("60.00"));
        novel.setWordCount(30000);
        novel.setChapterCount(0);
        novel.setStatus(StatusEnum.NOVEL_ONLINE);
        novel.setReadCount(0);
        novel.setCollectCount(0);
        novel.setRecommendCount(0);
        novel.setMonthlyTicketCount(0);
        novel.setRatingCount(0);

        int rows = novelMapper.insert(novel);
        assertEquals(1, rows);
        assertNotNull(novel.getId());

        Novel fetched = novelMapper.selectById(novel.getId());
        assertEquals("测试小说CRUD", fetched.getTitle());
        assertEquals(new BigDecimal("60.00"), fetched.getPrice());
    }

    @Test
    @DisplayName("NovelMapper - 根据ID查询小说")
    void testNovelSelectById() {
        Novel novel = novelMapper.selectById(1L);
        assertNotNull(novel);
        assertEquals("斗破苍穹", novel.getTitle());
        assertEquals("玄幻", novel.getCategory());
        assertEquals(2L, novel.getAuthorId());
    }

    @Test
    @DisplayName("NovelMapper - 更新小说状态")
    void testNovelUpdateStatus() {
        Novel novel = novelMapper.selectById(3L);
        assertNotNull(novel);
        novel.setStatus(StatusEnum.NOVEL_ONLINE);
        novel.setReadCount(9999);

        int rows = novelMapper.updateById(novel);
        assertEquals(1, rows);

        Novel updated = novelMapper.selectById(3L);
        assertEquals(StatusEnum.NOVEL_ONLINE, updated.getStatus());
        assertEquals(9999, updated.getReadCount());
    }

    @Test
    @DisplayName("NovelMapper - 按分类条件查询")
    void testNovelSelectByCategory() {
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getCategory, "玄幻");
        wrapper.eq(Novel::getStatus, StatusEnum.NOVEL_ONLINE);
        List<Novel> novels = novelMapper.selectList(wrapper);

        assertNotNull(novels);
        assertFalse(novels.isEmpty());
        novels.forEach(n -> {
            assertEquals("玄幻", n.getCategory());
            assertEquals(StatusEnum.NOVEL_ONLINE, n.getStatus());
        });
    }

    @Test
    @DisplayName("NovelMapper - 删除小说")
    void testNovelDelete() {
        Novel novel = new Novel();
        novel.setTitle("待删除小说");
        novel.setAuthorId(2L);
        novel.setAuthorName("天蚕土豆");
        novel.setPrice(BigDecimal.ZERO);
        novel.setWordCount(0);
        novel.setChapterCount(0);
        novel.setStatus(0);
        novel.setReadCount(0);
        novel.setCollectCount(0);
        novel.setRecommendCount(0);
        novel.setMonthlyTicketCount(0);
        novel.setRatingCount(0);
        novelMapper.insert(novel);

        int rows = novelMapper.deleteById(novel.getId());
        assertEquals(1, rows);
        assertNull(novelMapper.selectById(novel.getId()));
    }

    // ==================== ChapterMapper CRUD ====================

    @Test
    @DisplayName("ChapterMapper - 插入章节")
    void testChapterInsert() {
        Chapter chapter = new Chapter();
        chapter.setNovelId(1L);
        chapter.setTitle("第三章 测试章节");
        chapter.setContent("测试内容");
        chapter.setChapterOrder(3);
        chapter.setWordCount(2000);
        chapter.setPrice(new BigDecimal("10.00"));
        chapter.setIsFree(0);
        chapter.setStatus(StatusEnum.CHAPTER_APPROVED);

        int rows = chapterMapper.insert(chapter);
        assertEquals(1, rows);
        assertNotNull(chapter.getId());

        Chapter fetched = chapterMapper.selectById(chapter.getId());
        assertEquals("第三章 测试章节", fetched.getTitle());
        assertEquals(1L, fetched.getNovelId());
        assertEquals(3, fetched.getChapterOrder());
    }

    @Test
    @DisplayName("ChapterMapper - 按小说ID查询章节列表")
    void testChapterSelectByNovelId() {
        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Chapter::getNovelId, 1L);
        wrapper.orderByAsc(Chapter::getChapterOrder);
        List<Chapter> chapters = chapterMapper.selectList(wrapper);

        assertNotNull(chapters);
        assertEquals(2, chapters.size());
        assertEquals(1, chapters.get(0).getChapterOrder());
        assertEquals(2, chapters.get(1).getChapterOrder());
    }

    @Test
    @DisplayName("ChapterMapper - 更新章节状态")
    void testChapterUpdateStatus() {
        Chapter chapter = chapterMapper.selectById(1L);
        assertNotNull(chapter);
        chapter.setStatus(StatusEnum.CHAPTER_REJECTED);
        chapter.setReviewReason("内容违规");

        int rows = chapterMapper.updateById(chapter);
        assertEquals(1, rows);

        Chapter updated = chapterMapper.selectById(1L);
        assertEquals(StatusEnum.CHAPTER_REJECTED, updated.getStatus());
        assertEquals("内容违规", updated.getReviewReason());
    }

    // ==================== CategoryMapper CRUD ====================

    @Test
    @DisplayName("CategoryMapper - 插入分类")
    void testCategoryInsert() {
        Category category = new Category();
        category.setName("武侠");
        category.setDescription("武侠小说");
        category.setSortOrder(4);
        category.setStatus(1);

        int rows = categoryMapper.insert(category);
        assertEquals(1, rows);
        assertNotNull(category.getId());

        Category fetched = categoryMapper.selectById(category.getId());
        assertEquals("武侠", fetched.getName());
    }

    @Test
    @DisplayName("CategoryMapper - 查询所有启用分类")
    void testCategorySelectEnabled() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1);
        wrapper.orderByAsc(Category::getSortOrder);
        List<Category> categories = categoryMapper.selectList(wrapper);

        assertNotNull(categories);
        assertFalse(categories.isEmpty());
        categories.forEach(c -> assertEquals(1, c.getStatus()));
    }

    // ==================== PurchaseMapper CRUD ====================

    @Test
    @DisplayName("PurchaseMapper - 插入购买记录")
    void testPurchaseInsert() {
        Purchase purchase = new Purchase();
        purchase.setOrderNo("ORD_TEST_001");
        purchase.setUserId(3L);
        purchase.setNovelId(2L);
        purchase.setPurchaseType(1);
        purchase.setAmount(new BigDecimal("80.00"));
        purchase.setRechargeAmount(new BigDecimal("60.00"));
        purchase.setGiftAmount(new BigDecimal("20.00"));
        purchase.setStatus(StatusEnum.PURCHASE_PAID);

        int rows = purchaseMapper.insert(purchase);
        assertEquals(1, rows);
        assertNotNull(purchase.getId());
    }

    @Test
    @DisplayName("PurchaseMapper - 查询购买总金额")
    void testPurchaseSelectSumAmount() {
        BigDecimal sum = purchaseMapper.selectSumOfAmount();
        assertNotNull(sum);
        assertTrue(sum.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("PurchaseMapper - 按用户查询购买记录")
    void testPurchaseSelectByUser() {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, 3L);
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);

        assertNotNull(purchases);
        assertFalse(purchases.isEmpty());
        purchases.forEach(p -> assertEquals(3L, p.getUserId()));
    }

    // ==================== FavoriteMapper CRUD ====================

    @Test
    @DisplayName("FavoriteMapper - 插入收藏记录")
    void testFavoriteInsert() {
        Favorite favorite = new Favorite();
        favorite.setUserId(2L);
        favorite.setNovelId(1L);

        int rows = favoriteMapper.insert(favorite);
        assertEquals(1, rows);
        assertNotNull(favorite.getId());
    }

    @Test
    @DisplayName("FavoriteMapper - 查询用户收藏列表")
    void testFavoriteSelectByUser() {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, 3L);
        List<Favorite> favorites = favoriteMapper.selectList(wrapper);

        assertNotNull(favorites);
        assertEquals(2, favorites.size());
    }

    // ==================== ReadingHistoryMapper CRUD ====================

    @Test
    @DisplayName("ReadingHistoryMapper - 插入阅读历史")
    void testReadingHistoryInsert() {
        ReadingHistory history = new ReadingHistory();
        history.setUserId(3L);
        history.setNovelId(2L);
        history.setChapterId(3L);
        history.setChapterOrder(1);
        history.setProgress(30);

        int rows = readingHistoryMapper.insert(history);
        assertEquals(1, rows);
        assertNotNull(history.getId());
    }

    @Test
    @DisplayName("ReadingHistoryMapper - 按用户查询阅读历史")
    void testReadingHistorySelectByUser() {
        LambdaQueryWrapper<ReadingHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReadingHistory::getUserId, 3L);
        wrapper.orderByDesc(ReadingHistory::getUpdateTime);
        List<ReadingHistory> histories = readingHistoryMapper.selectList(wrapper);

        assertNotNull(histories);
        assertFalse(histories.isEmpty());
    }

    // ==================== CommentMapper CRUD ====================

    @Test
    @DisplayName("CommentMapper - 插入评论")
    void testCommentInsert() {
        Comment comment = new Comment();
        comment.setNovelId(1L);
        comment.setUserId(3L);
        comment.setContent("测试评论内容");
        comment.setLikeCount(0);
        comment.setStatus(1);

        int rows = commentMapper.insert(comment);
        assertEquals(1, rows);
        assertNotNull(comment.getId());
    }

    @Test
    @DisplayName("CommentMapper - 按小说查询评论")
    void testCommentSelectByNovel() {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getNovelId, 1L);
        wrapper.eq(Comment::getStatus, 1);
        List<Comment> comments = commentMapper.selectList(wrapper);

        assertNotNull(comments);
        assertFalse(comments.isEmpty());
        comments.forEach(c -> assertEquals(1L, c.getNovelId()));
    }

    // ==================== OrderMapper CRUD ====================

    @Test
    @DisplayName("OrderMapper - 插入订单")
    void testOrderInsert() {
        Order order = new Order();
        order.setOrderNo("ORD_TEST_ORDER_001");
        order.setUserId(3L);
        order.setNovelId(2L);
        order.setOrderType(1);
        order.setTotalAmount(new BigDecimal("80.00"));
        order.setPayAmount(new BigDecimal("80.00"));
        order.setRechargeAmount(new BigDecimal("60.00"));
        order.setGiftAmount(new BigDecimal("20.00"));
        order.setPaymentMethod("balance");
        order.setStatus(0);

        int rows = orderMapper.insert(order);
        assertEquals(1, rows);
        assertNotNull(order.getId());
    }

    @Test
    @DisplayName("OrderMapper - 按用户查询订单")
    void testOrderSelectByUser() {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, 3L);
        List<Order> orders = orderMapper.selectList(wrapper);

        assertNotNull(orders);
        assertFalse(orders.isEmpty());
    }

    // ==================== RechargePackageMapper CRUD ====================

    @Test
    @DisplayName("RechargePackageMapper - 查询充值套餐")
    void testRechargePackageSelect() {
        LambdaQueryWrapper<RechargePackage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RechargePackage::getStatus, 1);
        wrapper.orderByAsc(RechargePackage::getSortOrder);
        List<RechargePackage> packages = rechargePackageMapper.selectList(wrapper);

        assertNotNull(packages);
        assertFalse(packages.isEmpty());
        assertTrue(packages.get(0).getPrice().compareTo(BigDecimal.ZERO) > 0);
    }
}
