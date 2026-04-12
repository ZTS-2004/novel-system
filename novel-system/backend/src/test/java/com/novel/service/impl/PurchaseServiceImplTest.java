package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.StatusEnum;
import com.novel.dto.PurchaseDTO;
import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import com.novel.entity.Purchase;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.mapper.UserMapper;
import com.novel.vo.NovelVO;
import com.novel.service.PricingService;
import com.novel.util.MybatisPlusTestHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PurchaseServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private PurchaseMapper purchaseMapper;

    @Mock
    private ChapterMapper chapterMapper;

    @Mock
    private PricingService pricingService;

    @InjectMocks
    private PurchaseServiceImpl purchaseService;

    private User testUser;
    private Novel testNovel;
    private Chapter testChapter;
    private static final Long TEST_USER_ID = 1L;
    private static final Long TEST_NOVEL_ID = 10L;
    private static final Long TEST_CHAPTER_ID = 100L;

    @BeforeAll
    static void initMybatisPlusCache() {
        MybatisPlusTestHelper.initCache();
    }

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(TEST_USER_ID);
        testUser.setUsername("testuser");
        testUser.setRechargeBalance(new BigDecimal("200"));
        testUser.setGiftBalance(new BigDecimal("50"));

        testNovel = new Novel();
        testNovel.setId(TEST_NOVEL_ID);
        testNovel.setTitle("斗破苍穹");
        testNovel.setPrice(new BigDecimal("100"));
        testNovel.setStatus(StatusEnum.NOVEL_ONLINE);
        testNovel.setAuthorId(99L);

        testChapter = new Chapter();
        testChapter.setId(TEST_CHAPTER_ID);
        testChapter.setNovelId(TEST_NOVEL_ID);
        testChapter.setTitle("第五章 炼药师大会");
        testChapter.setChapterOrder(5);
        testChapter.setStatus(StatusEnum.CHAPTER_APPROVED);
    }

    @Test
    @DisplayName("购买整本小说 - 成功")
    void testPurchaseWholeNovelSuccess() {
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(TEST_NOVEL_ID);
        dto.setPurchaseType(1);

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(purchaseMapper.selectCount(any())).thenReturn(0L);
        when(pricingService.calculateWholeBookDiscountPrice(testNovel, TEST_USER_ID)).thenReturn(new BigDecimal("80"));
        when(userMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);
        when(purchaseMapper.insert(any(Purchase.class))).thenReturn(1);

        assertDoesNotThrow(() -> purchaseService.purchase(TEST_USER_ID, dto));

        verify(purchaseMapper).insert(any(Purchase.class));
    }

    @Test
    @DisplayName("购买单章 - 成功")
    void testPurchaseChapterSuccess() {
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(TEST_NOVEL_ID);
        dto.setChapterId(TEST_CHAPTER_ID);
        dto.setPurchaseType(2);

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(chapterMapper.selectById(TEST_CHAPTER_ID)).thenReturn(testChapter);
        when(purchaseMapper.selectCount(any())).thenReturn(0L);
        when(pricingService.getFreeChaptersCount()).thenReturn(3);
        when(pricingService.calculateChapterPrice(testNovel, testChapter)).thenReturn(new BigDecimal("10"));
        when(userMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);
        when(purchaseMapper.insert(any(Purchase.class))).thenReturn(1);

        assertDoesNotThrow(() -> purchaseService.purchase(TEST_USER_ID, dto));

        verify(chapterMapper).selectById(TEST_CHAPTER_ID);
    }

    @Test
    @DisplayName("购买 - 用户不存在")
    void testPurchaseUserNotFound() {
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(TEST_NOVEL_ID);

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> purchaseService.purchase(TEST_USER_ID, dto));
        assertEquals(ErrorCode.USER_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("购买 - 小说不存在")
    void testPurchaseNovelNotFound() {
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(999L);

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> purchaseService.purchase(TEST_USER_ID, dto));
        assertEquals(ErrorCode.NOVEL_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("购买 - 小说已下架")
    void testPurchaseNovelOffline() {
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(TEST_NOVEL_ID);

        testNovel.setStatus(StatusEnum.NOVEL_DOWN);

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);

        BizException exception = assertThrows(BizException.class, () -> purchaseService.purchase(TEST_USER_ID, dto));
        assertEquals(ErrorCode.NOVEL_OFFLINE.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("购买整本小说 - 已购买过")
    void testPurchaseAlreadyPurchased() {
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(TEST_NOVEL_ID);
        dto.setPurchaseType(1);

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(purchaseMapper.selectCount(any())).thenReturn(1L);

        BizException exception = assertThrows(BizException.class, () -> purchaseService.purchase(TEST_USER_ID, dto));
        assertEquals(ErrorCode.ALREADY_PURCHASED.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("购买单章 - 余额不足")
    void testPurchaseInsufficientBalance() {
        User poorUser = new User();
        poorUser.setId(TEST_USER_ID);
        poorUser.setRechargeBalance(new BigDecimal("5"));
        poorUser.setGiftBalance(new BigDecimal("2"));

        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(TEST_NOVEL_ID);
        dto.setChapterId(TEST_CHAPTER_ID);
        dto.setPurchaseType(2);

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(poorUser);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(chapterMapper.selectById(TEST_CHAPTER_ID)).thenReturn(testChapter);
        when(purchaseMapper.selectCount(any())).thenReturn(0L);
        when(pricingService.getFreeChaptersCount()).thenReturn(3);
        when(pricingService.calculateChapterPrice(testNovel, testChapter)).thenReturn(new BigDecimal("50"));

        BizException exception = assertThrows(BizException.class, () -> purchaseService.purchase(TEST_USER_ID, dto));
        assertEquals(ErrorCode.INSUFFICIENT_BALANCE.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("购买单章 - 章节不存在")
    void testPurchaseChapterNotFound() {
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(TEST_NOVEL_ID);
        dto.setChapterId(999L);
        dto.setPurchaseType(2);

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(chapterMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> purchaseService.purchase(TEST_USER_ID, dto));
        assertEquals(ErrorCode.CHAPTER_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("检查是否已购买 - 已购买")
    void testHasPurchasedTrue() {
        when(purchaseMapper.selectCount(any())).thenReturn(1L);

        Boolean result = purchaseService.hasPurchased(TEST_USER_ID, TEST_NOVEL_ID);

        assertTrue(result);
    }

    @Test
    @DisplayName("检查是否已购买 - 未购买")
    void testHasPurchasedFalse() {
        when(purchaseMapper.selectCount(any())).thenReturn(0L);

        Boolean result = purchaseService.hasPurchased(TEST_USER_ID, TEST_NOVEL_ID);

        assertFalse(result);
    }

    @Test
    @DisplayName("获取已购小说列表 - 有记录")
    void testGetPurchasedNovelsHasRecords() {
        Purchase purchase1 = new Purchase();
        purchase1.setId(1L);
        purchase1.setUserId(TEST_USER_ID);
        purchase1.setNovelId(TEST_NOVEL_ID);

        when(purchaseMapper.selectList(any())).thenReturn(Arrays.asList(purchase1));
        when(novelMapper.selectBatchIds(anyList())).thenReturn(Arrays.asList(testNovel));

        List<NovelVO> result = purchaseService.getPurchasedNovels(TEST_USER_ID);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("斗破苍穹", result.get(0).getTitle());
    }

    @Test
    @DisplayName("获取已购小说列表 - 无记录")
    void testGetPurchasedNovelsEmpty() {
        when(purchaseMapper.selectList(any())).thenReturn(Collections.emptyList());

        List<NovelVO> result = purchaseService.getPurchasedNovels(TEST_USER_ID);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("获取已购章节ID列表 - 成功")
    void testGetPurchasedChapterIdsSuccess() {
        Purchase purchase1 = new Purchase();
        purchase1.setId(1L);
        purchase1.setChapterId(101L);

        Purchase purchase2 = new Purchase();
        purchase2.setId(2L);
        purchase2.setChapterId(102L);

        when(purchaseMapper.selectList(any())).thenReturn(Arrays.asList(purchase1, purchase2));

        List<Long> result = purchaseService.getPurchasedChapterIds(TEST_USER_ID, TEST_NOVEL_ID);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(101L));
        assertTrue(result.contains(102L));
    }
}
