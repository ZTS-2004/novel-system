package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PurchaseServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private PurchaseMapper purchaseMapper;

    @Mock
    private ChapterMapper chapterMapper;

    @InjectMocks
    private PurchaseServiceImpl purchaseService;

    private User testUser;
    private Novel testNovel;
    private Chapter testChapter;
    private Chapter freeChapter;
    private PurchaseDTO purchaseDTO;

    @BeforeEach
    void setUp() {
        // 初始化测试用户
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRechargeBalance(new BigDecimal("100"));
        testUser.setGiftBalance(new BigDecimal("50"));
        testUser.setRole("USER");
        testUser.setStatus(1);

        // 初始化测试小说
        testNovel = new Novel();
        testNovel.setId(1L);
        testNovel.setTitle("测试小说");
        testNovel.setAuthorId(100L);
        testNovel.setPrice(new BigDecimal("200"));
        testNovel.setStatus(StatusEnum.NOVEL_ONLINE);

        // 初始化测试章节（付费章节）
        testChapter = new Chapter();
        testChapter.setId(1L);
        testChapter.setNovelId(1L);
        testChapter.setTitle("第一章");
        testChapter.setChapterOrder(5); // 非免费章节（>3）
        testChapter.setStatus(StatusEnum.CHAPTER_APPROVED);

        // 初始化免费章节
        freeChapter = new Chapter();
        freeChapter.setId(2L);
        freeChapter.setNovelId(1L);
        freeChapter.setTitle("第二章");
        freeChapter.setChapterOrder(2); // 免费章节（<=3）
        freeChapter.setStatus(StatusEnum.CHAPTER_APPROVED);

        // 初始化购买DTO
        purchaseDTO = new PurchaseDTO();
        purchaseDTO.setNovelId(1L);
        purchaseDTO.setChapterId(1L);
        purchaseDTO.setPurchaseType(1);
    }

    // ==================== 测试场景 4: 免费章节无需购买 ====================

    @Test
    @DisplayName("购买章节 - 免费章节无需购买")
    void testPurchaseFreeChapter() {
        PurchaseDTO freeChapterDTO = new PurchaseDTO();
        freeChapterDTO.setNovelId(1L);
        freeChapterDTO.setChapterId(2L);
        freeChapterDTO.setPurchaseType(1);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(chapterMapper.selectById(2L)).thenReturn(freeChapter);

        BizException exception = assertThrows(BizException.class, () -> {
            purchaseService.purchase(1L, freeChapterDTO);
        });

        assertEquals(com.novel.common.enums.ErrorCode.CHAPTER_FREE.getCode(), exception.getCode());
        verify(purchaseMapper, never()).insert(any(Purchase.class));
    }

    // ==================== 测试场景 5: 获取已购章节列表 ====================

    @Test
    @DisplayName("获取已购章节ID列表 - 成功")
    void testGetPurchasedChapters() {
        Purchase purchase1 = new Purchase();
        purchase1.setId(1L);
        purchase1.setUserId(1L);
        purchase1.setNovelId(1L);
        purchase1.setChapterId(1L);

        Purchase purchase2 = new Purchase();
        purchase2.setId(2L);
        purchase2.setUserId(1L);
        purchase2.setNovelId(1L);
        purchase2.setChapterId(2L);

        List<Purchase> purchases = Arrays.asList(purchase1, purchase2);

        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(purchases);

        List<Long> chapterIds = purchaseService.getPurchasedChapterIds(1L, 1L);

        assertNotNull(chapterIds);
        assertEquals(2, chapterIds.size());
        assertTrue(chapterIds.contains(1L));
        assertTrue(chapterIds.contains(2L));
    }

    @Test
    @DisplayName("获取已购章节ID列表 - 无已购章节")
    void testGetPurchasedChaptersEmpty() {
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        List<Long> chapterIds = purchaseService.getPurchasedChapterIds(1L, 1L);

        assertNotNull(chapterIds);
        assertTrue(chapterIds.isEmpty());
    }

    // ==================== 测试场景 6: 购买历史分页查询 ====================

    @Test
    @DisplayName("获取购买历史 - 分页查询成功")
    void testGetPurchaseHistory() {
        Purchase purchase1 = new Purchase();
        purchase1.setId(1L);
        purchase1.setUserId(1L);
        purchase1.setNovelId(1L);
        purchase1.setAmount(new BigDecimal("20"));

        Purchase purchase2 = new Purchase();
        purchase2.setId(2L);
        purchase2.setUserId(1L);
        purchase2.setNovelId(2L);
        purchase2.setAmount(new BigDecimal("30"));

        Page<Purchase> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(purchase1, purchase2));
        mockPage.setTotal(2);

        when(purchaseMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);

        Page<Purchase> result = purchaseService.getPurchaseHistory(1L, 1, 10);

        assertNotNull(result);
        assertEquals(2, result.getRecords().size());
        assertEquals(2, result.getTotal());
    }

    @Test
    @DisplayName("获取购买历史 - 空记录")
    void testGetPurchaseHistoryEmpty() {
        Page<Purchase> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Collections.emptyList());
        mockPage.setTotal(0);

        when(purchaseMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);

        Page<Purchase> result = purchaseService.getPurchaseHistory(999L, 1, 10);

        assertNotNull(result);
        assertTrue(result.getRecords().isEmpty());
        assertEquals(0, result.getTotal());
    }

    // ==================== 边界测试场景 ====================

    @Test
    @DisplayName("购买章节 - 用户不存在")
    void testPurchaseChapterUserNotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            purchaseService.purchase(999L, purchaseDTO);
        });

        assertEquals(com.novel.common.enums.ErrorCode.USER_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("购买章节 - 小说不存在")
    void testPurchaseChapterNovelNotFound() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            purchaseService.purchase(1L, purchaseDTO);
        });

        assertEquals(com.novel.common.enums.ErrorCode.NOVEL_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("购买章节 - 小说未上架")
    void testPurchaseChapterNovelOffline() {
        Novel offlineNovel = new Novel();
        offlineNovel.setId(1L);
        offlineNovel.setStatus(StatusEnum.NOVEL_DOWN);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(offlineNovel);

        BizException exception = assertThrows(BizException.class, () -> {
            purchaseService.purchase(1L, purchaseDTO);
        });

        assertEquals(com.novel.common.enums.ErrorCode.NOVEL_OFFLINE.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("检查是否已购买整本小说 - 已购买")
    void testHasPurchasedTrue() {
        when(purchaseMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        Boolean result = purchaseService.hasPurchased(1L, 1L);

        assertTrue(result);
    }

    @Test
    @DisplayName("检查是否已购买整本小说 - 未购买")
    void testHasPurchasedFalse() {
        when(purchaseMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        Boolean result = purchaseService.hasPurchased(1L, 1L);

        assertFalse(result);
    }

    @Test
    @DisplayName("购买章节 - 章节不存在")
    void testPurchaseChapterNotFound() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(chapterMapper.selectById(999L)).thenReturn(null);

        PurchaseDTO notFoundDTO = new PurchaseDTO();
        notFoundDTO.setNovelId(1L);
        notFoundDTO.setChapterId(999L);
        notFoundDTO.setPurchaseType(1);

        BizException exception = assertThrows(BizException.class, () -> {
            purchaseService.purchase(1L, notFoundDTO);
        });

        assertEquals(com.novel.common.enums.ErrorCode.CHAPTER_NOT_FOUND.getCode(), exception.getCode());
    }
}
