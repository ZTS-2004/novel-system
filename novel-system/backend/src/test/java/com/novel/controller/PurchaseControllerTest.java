package com.novel.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.novel.exception.BizException;
import com.novel.exception.GlobalExceptionHandler;
import com.novel.service.PurchaseService;
import com.novel.vo.NovelVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PurchaseControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private PurchaseService purchaseService;

    @InjectMocks
    private PurchaseController purchaseController;

    private String authToken;
    private static final Long TEST_USER_ID = 1L;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(purchaseController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        authToken = "test-jwt-token";
    }

    @Test
    @DisplayName("购买小说章节 - 成功")
    void testPurchaseSuccess() throws Exception {
        mockMvc.perform(post("/users/me/purchases")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"novelId\":1,\"chapterId\":10,\"amount\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(201));
    }

    @Test
    @DisplayName("购买小说章节 - 余额不足")
    void testPurchaseInsufficientBalance() throws Exception {
        doThrow(new BizException(com.novel.common.enums.ErrorCode.INSUFFICIENT_BALANCE))
                .when(purchaseService).purchase(eq(TEST_USER_ID), any());

        mockMvc.perform(post("/users/me/purchases")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"novelId\":1,\"chapterId\":10,\"amount\":10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(4001));
    }

    @Test
    @DisplayName("购买小说章节 - 已购买过")
    void testPurchaseChapterAlreadyPurchased() throws Exception {
        doThrow(new BizException(com.novel.common.enums.ErrorCode.ALREADY_PURCHASED))
                .when(purchaseService).purchase(eq(TEST_USER_ID), any());

        mockMvc.perform(post("/users/me/purchases")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"novelId\":1,\"chapterId\":10,\"amount\":10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(4010));
    }

    @Test
    @DisplayName("获取已购小说列表 - 成功")
    void testGetPurchasedNovelsSuccess() throws Exception {
        java.util.List<NovelVO> novels = Arrays.asList(
                NovelVO.builder().id(1L).title("斗破苍穹").authorName("天蚕土豆").build(),
                NovelVO.builder().id(2L).title("完美世界").authorName("辰东").build()
        );

        when(purchaseService.getPurchasedNovels(TEST_USER_ID)).thenReturn(novels);

        mockMvc.perform(get("/users/me/purchases")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].title").value("斗破苍穹"));
    }

    @Test
    @DisplayName("获取已购小说列表 - 空列表")
    void testGetPurchasedNovelsEmpty() throws Exception {
        when(purchaseService.getPurchasedNovels(TEST_USER_ID)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/users/me/purchases")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    @DisplayName("获取已购章节ID列表 - 成功")
    void testGetPurchasedChapterIdsSuccess() throws Exception {
        java.util.List<Long> chapterIds = Arrays.asList(1L, 2L, 3L, 4L, 5L);

        when(purchaseService.getPurchasedChapterIds(eq(TEST_USER_ID), eq(1L))).thenReturn(chapterIds);

        mockMvc.perform(get("/users/me/purchases/chapters/1")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(5));
    }
}