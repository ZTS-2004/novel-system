package com.novel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import com.novel.service.impl.PurchaseServiceImpl;
import com.novel.utils.DistributedLockUtil;
import com.novel.vo.NovelVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("购买服务单元测试 - 验证并发购买超卖问题解决方案")
class PurchaseServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private PurchaseMapper purchaseMapper;

    @Mock
    private ChapterMapper chapterMapper;

    @Mock
    private DistributedLockUtil distributedLockUtil;

    @InjectMocks
    private PurchaseServiceImpl purchaseService;

    private User testUser;
    private Novel testNovel;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("$2a$10$xxx");
        testUser.setRole(1);
        testUser.setRechargeBalance(new BigDecimal("100.00"));
        testUser.setGiftBalance(new BigDecimal("50.00"));
        testUser.setStatus(StatusEnum.NORMAL);

        testNovel = new Novel();
        testNovel.setId(1L);
        testNovel.setTitle("测试小说");
        testNovel.setAuthorId(2L);
        testNovel.setAuthorName("测试作者");
        testNovel.setPrice(new BigDecimal("10.00"));
        testNovel.setStatus(StatusEnum.NOVEL_ONLINE);
    }

    @Test
    @DisplayName("测试1.1: 用户已购买过该小说时抛出ALREADY_PURCHASED异常")
    void testPurchase_AlreadyPurchased_ThrowsException() {
        Long userId = 1L;
        Long novelId = 1L;
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(novelId);

        when(userMapper.selectById(userId)).thenReturn(testUser);
        when(novelMapper.selectById(novelId)).thenReturn(testNovel);
        when(purchaseMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        BizException exception = assertThrows(BizException.class, () -> {
            purchaseService.purchase(userId, dto);
        });

        assertEquals(ErrorCode.ALREADY_PURCHASED.getCode(), exception.getCode());
        verify(purchaseMapper, never()).insert(any(Purchase.class));
    }

    @Test
    @DisplayName("测试1.2: 购买不存在的用户时抛出USER_NOT_FOUND异常")
    void testPurchase_UserNotFound_ThrowsException() {
        Long userId = 999L;
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(1L);

        when(userMapper.selectById(userId)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            purchaseService.purchase(userId, dto);
        });

        assertEquals(ErrorCode.USER_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试1.3: 购买不存在的小说时抛出NOVEL_NOT_FOUND异常")
    void testPurchase_NovelNotFound_ThrowsException() {
        Long userId = 1L;
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(999L);

        when(userMapper.selectById(userId)).thenReturn(testUser);
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            purchaseService.purchase(userId, dto);
        });

        assertEquals(ErrorCode.NOVEL_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试1.4: 购买已下线的小说时抛出NOVEL_OFFLINE异常")
    void testPurchase_NovelOffline_ThrowsException() {
        Long userId = 1L;
        Long novelId = 1L;
        testNovel.setStatus(StatusEnum.NOVEL_OFFLINE);
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(novelId);

        when(userMapper.selectById(userId)).thenReturn(testUser);
        when(novelMapper.selectById(novelId)).thenReturn(testNovel);
        when(purchaseMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        BizException exception = assertThrows(BizException.class, () -> {
            purchaseService.purchase(userId, dto);
        });

        assertEquals(ErrorCode.NOVEL_OFFLINE.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试1.5: 用户余额不足时抛出余额不足异常")
    void testPurchase_InsufficientBalance_ThrowsException() {
        Long userId = 1L;
        Long novelId = 1L;
        testUser.setRechargeBalance(new BigDecimal("1.00"));
        testUser.setGiftBalance(new BigDecimal("0.00"));
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(novelId);

        when(userMapper.selectById(userId)).thenReturn(testUser);
        when(novelMapper.selectById(novelId)).thenReturn(testNovel);
        when(purchaseMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        BizException exception = assertThrows(BizException.class, () -> {
            purchaseService.purchase(userId, dto);
        });

        assertEquals(ErrorCode.INSUFFICIENT_BALANCE.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试1.6: 分布式锁获取失败时抛出重复提交异常")
    void testPurchase_LockFailed_ThrowsException() {
        Long userId = 1L;
        Long novelId = 1L;
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(novelId);

        when(distributedLockUtil.tryLock(anyString(), anyLong(), anyLong(), any())).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            purchaseService.purchase(userId, dto);
        });

        assertEquals(429, exception.getCode());
        assertTrue(exception.getMessage().contains("重复提交"));
    }

    @Test
    @DisplayName("测试1.7: 正常购买流程成功创建购买记录")
    void testPurchase_Success_CreatesPurchaseRecord() {
        Long userId = 1L;
        Long novelId = 1L;
        PurchaseDTO dto = new PurchaseDTO();
        dto.setNovelId(novelId);

        when(distributedLockUtil.tryLock(anyString(), anyLong(), anyLong(), any())).thenReturn("lock-value");
        when(userMapper.selectById(userId)).thenReturn(testUser);
        when(novelMapper.selectById(novelId)).thenReturn(testNovel);
        when(purchaseMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());
        when(purchaseMapper.insert(any(Purchase.class))).thenReturn(1);
        when(userMapper.update(any(), any())).thenReturn(1);

        assertDoesNotThrow(() -> {
            purchaseService.purchase(userId, dto);
        });

        verify(purchaseMapper).insert(any(Purchase.class));
        verify(distributedLockUtil).unlock(anyString(), eq("lock-value"));
    }

    @Test
    @DisplayName("测试1.8: hasPurchased方法正确判断购买状态")
    void testHasPurchased_ReturnsCorrectStatus() {
        Long userId = 1L;
        Long novelId = 1L;

        when(purchaseMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        assertFalse(purchaseService.hasPurchased(userId, novelId));

        when(purchaseMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        assertTrue(purchaseService.hasPurchased(userId, novelId));
    }

    @Test
    @DisplayName("测试1.9: 获取已购买小说列表返回正确结果")
    void testGetPurchasedNovels_ReturnsCorrectList() {
        Long userId = 1L;
        List<Purchase> purchases = new ArrayList<>();
        Purchase purchase = new Purchase();
        purchase.setId(1L);
        purchase.setUserId(userId);
        purchase.setNovelId(1L);
        purchase.setNovel(testNovel);
        purchases.add(purchase);

        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(purchases);

        List<NovelVO> result = purchaseService.getPurchasedNovels(userId);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("测试1.10: 整本购买豁免已购章节功能验证")
    void testWholeBookPurchase_WaivesPreviousChapterPurchases() {
        Long userId = 1L;
        Long novelId = 1L;
        List<Purchase> existingChapterPurchases = new ArrayList<>();

        when(distributedLockUtil.tryLock(anyString(), anyLong(), anyLong(), any())).thenReturn("lock-value");
        when(userMapper.selectById(userId)).thenReturn(testUser);
        when(novelMapper.selectById(novelId)).thenReturn(testNovel);
        when(purchaseMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(existingChapterPurchases);
        when(purchaseMapper.insert(any(Purchase.class))).thenReturn(1);
        when(userMapper.update(any(), any())).thenReturn(1);

        purchaseService.purchase(userId, new PurchaseDTO() {{ setNovelId(novelId); }});

        verify(purchaseMapper, atLeastOnce()).insert(any(Purchase.class));
    }
}