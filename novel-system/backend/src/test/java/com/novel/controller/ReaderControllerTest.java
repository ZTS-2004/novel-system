package com.novel.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.novel.common.PageResult;
import com.novel.exception.BizException;
import com.novel.exception.GlobalExceptionHandler;
import com.novel.service.ReaderService;
import com.novel.vo.NovelVO;
import com.novel.vo.ReadingHistoryVO;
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
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ReaderControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private ReaderService readerService;

    @InjectMocks
    private ReaderController readerController;

    private static final Long TEST_USER_ID = 1L;
    private static final Long TEST_NOVEL_ID = 10L;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(readerController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("搜索小说 - 成功")
    void testSearchNovelsSuccess() throws Exception {
        NovelVO novelVO = NovelVO.builder().id(TEST_NOVEL_ID).title("斗破苍穹").build();
        PageResult<NovelVO> pageResult = new PageResult<>(Arrays.asList(novelVO), 1L, 1, 20);

        when(readerService.searchNovels("斗破", 1, 20)).thenReturn(pageResult);

        mockMvc.perform(get("/search")
                        .param("keyword", "斗破")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records[0].title").value("斗破苍穹"));
    }

    @Test
    @DisplayName("搜索小说 - 关键词为空")
    void testSearchNovelsEmptyKeyword() throws Exception {
        PageResult<NovelVO> pageResult = new PageResult<>(Collections.emptyList(), 0L, 1, 20);
        when(readerService.searchNovels("", 1, 20)).thenReturn(pageResult);

        mockMvc.perform(get("/search")
                        .param("keyword", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records").isEmpty());
    }

    @Test
    @DisplayName("获取热门小说 - 成功")
    void testGetHotNovelsSuccess() throws Exception {
        NovelVO novelVO = NovelVO.builder().id(TEST_NOVEL_ID).title("斗破苍穹").build();
        when(readerService.getHotNovels(10)).thenReturn(Arrays.asList(novelVO));

        mockMvc.perform(get("/novels/hot")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].title").value("斗破苍穹"));
    }

    @Test
    @DisplayName("添加收藏 - 成功")
    void testAddFavoriteSuccess() throws Exception {
        mockMvc.perform(post("/users/me/favorites/{novelId}", TEST_NOVEL_ID)
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(201));
    }

    @Test
    @DisplayName("添加收藏 - 未登录")
    void testAddFavoriteNotLogin() throws Exception {
        mockMvc.perform(post("/users/me/favorites/{novelId}", TEST_NOVEL_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("添加收藏 - 小说已下架")
    void testAddFavoriteNovelOffline() throws Exception {
        doThrow(new BizException(4005, "小说已下架")).when(readerService).addFavorite(TEST_USER_ID, TEST_NOVEL_ID);

        mockMvc.perform(post("/users/me/favorites/{novelId}", TEST_NOVEL_ID)
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(4005));
    }

    @Test
    @DisplayName("取消收藏 - 成功")
    void testRemoveFavoriteSuccess() throws Exception {
        mockMvc.perform(delete("/users/me/favorites/{novelId}", TEST_NOVEL_ID)
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("检查收藏状态 - 已收藏")
    void testCheckFavoriteStatusTrue() throws Exception {
        when(readerService.checkFavoriteStatus(TEST_USER_ID, TEST_NOVEL_ID)).thenReturn(true);

        mockMvc.perform(get("/users/me/favorites/{novelId}/status", TEST_NOVEL_ID)
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("检查收藏状态 - 未收藏")
    void testCheckFavoriteStatusFalse() throws Exception {
        when(readerService.checkFavoriteStatus(null, TEST_NOVEL_ID)).thenReturn(false);

        mockMvc.perform(get("/users/me/favorites/{novelId}/status", TEST_NOVEL_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(false));
    }

    @Test
    @DisplayName("获取收藏列表 - 成功")
    void testGetFavoritesSuccess() throws Exception {
        NovelVO novelVO = NovelVO.builder().id(TEST_NOVEL_ID).title("斗破苍穹").build();
        PageResult<NovelVO> pageResult = new PageResult<>(Arrays.asList(novelVO), 1L, 1, 20);
        when(readerService.getFavorites(TEST_USER_ID, 1, 20)).thenReturn(pageResult);

        mockMvc.perform(get("/users/me/favorites")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].title").value("斗破苍穹"));
    }

    @Test
    @DisplayName("保存阅读历史 - 成功")
    void testSaveReadingHistorySuccess() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("novelId", TEST_NOVEL_ID);
        body.put("chapterId", 100L);
        body.put("chapterOrder", 1);
        body.put("progress", 50);

        mockMvc.perform(post("/users/me/history")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(201));
    }

    @Test
    @DisplayName("保存阅读历史 - 未登录")
    void testSaveReadingHistoryNotLogin() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("novelId", TEST_NOVEL_ID);
        body.put("chapterId", 100L);
        body.put("chapterOrder", 1);

        mockMvc.perform(post("/users/me/history")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("保存阅读历史 - 缺少必要参数")
    void testSaveReadingHistoryMissingParams() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("novelId", TEST_NOVEL_ID);

        mockMvc.perform(post("/users/me/history")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("获取阅读历史 - 成功")
    void testGetReadingHistorySuccess() throws Exception {
        ReadingHistoryVO historyVO = new ReadingHistoryVO();
        historyVO.setNovelId(TEST_NOVEL_ID);
        historyVO.setNovelTitle("斗破苍穹");
        PageResult<ReadingHistoryVO> pageResult = new PageResult<>(Arrays.asList(historyVO), 1L, 1, 20);
        when(readerService.getReadingHistory(TEST_USER_ID, 1, 20)).thenReturn(pageResult);

        mockMvc.perform(get("/users/me/history")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].novelTitle").value("斗破苍穹"));
    }

    @Test
    @DisplayName("获取阅读进度 - 成功")
    void testGetReadingProgressSuccess() throws Exception {
        ReadingHistoryVO historyVO = new ReadingHistoryVO();
        historyVO.setNovelId(TEST_NOVEL_ID);
        historyVO.setProgress(50);
        when(readerService.getReadingProgress(TEST_USER_ID, TEST_NOVEL_ID)).thenReturn(historyVO);

        mockMvc.perform(get("/users/me/history/{novelId}", TEST_NOVEL_ID)
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.progress").value(50));
    }

    @Test
    @DisplayName("获取阅读统计 - 成功")
    void testGetReadingStatsSuccess() throws Exception {
        Map<String, Object> stats = new HashMap<>();
        stats.put("readingDays", 30);
        stats.put("totalReadCount", 100);
        when(readerService.getReadingStats(TEST_USER_ID)).thenReturn(stats);

        mockMvc.perform(get("/users/me/stats")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.readingDays").value(30));
    }

    @Test
    @DisplayName("获取分类列表 - 成功")
    void testGetCategoriesSuccess() throws Exception {
        when(readerService.getCategories()).thenReturn(Arrays.asList("玄幻", "都市", "科幻"));

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(3));
    }
}
