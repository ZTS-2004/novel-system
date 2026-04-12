package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.exception.BizException;
import com.novel.exception.GlobalExceptionHandler;
import com.novel.service.ChapterService;
import com.novel.vo.ChapterContentVO;
import com.novel.vo.ChapterVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ChapterControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ChapterService chapterService;

    @InjectMocks
    private ChapterController chapterController;

    private String authToken;
    private static final Long TEST_USER_ID = 1L;
    private static final Long TEST_NOVEL_ID = 1L;
    private static final Long TEST_CHAPTER_ID = 10L;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(chapterController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        authToken = "test-jwt-token";
    }

    @Test
    @DisplayName("获取章节列表 - 成功")
    void testGetChapterListSuccess() throws Exception {
        List<ChapterVO> chapters = Arrays.asList(
                ChapterVO.builder().id(1L).novelId(TEST_NOVEL_ID).title("第一章").chapterOrder(1).isFree(true).build(),
                ChapterVO.builder().id(2L).novelId(TEST_NOVEL_ID).title("第二章").chapterOrder(2).isFree(false).build()
        );
        PageResult<ChapterVO> pageResult = new PageResult<>(chapters, 2, 1, 50);

        when(chapterService.getChapterListPaged(eq(TEST_NOVEL_ID), any(), eq(1), eq(50))).thenReturn(pageResult);

        mockMvc.perform(get("/novels/{novelId}/chapters", TEST_NOVEL_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.list").isArray())
                .andExpect(jsonPath("$.data.list.length()").value(2));
    }

    @Test
    @DisplayName("获取章节内容 - 成功")
    void testGetChapterContentSuccess() throws Exception {
        ChapterContentVO chapterContent = ChapterContentVO.builder()
                .id(TEST_CHAPTER_ID).novelId(TEST_NOVEL_ID)
                .title("第一章 陨落的天才").chapterOrder(1)
                .content("这里是章节内容...").wordCount(3000).isFree(true).canRead(true).build();

        when(chapterService.getChapterContent(eq(TEST_CHAPTER_ID), any())).thenReturn(chapterContent);

        mockMvc.perform(get("/novels/{novelId}/chapters/{id}", TEST_NOVEL_ID, TEST_CHAPTER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(TEST_CHAPTER_ID))
                .andExpect(jsonPath("$.data.content").value("这里是章节内容..."));
    }

    @Test
    @DisplayName("获取章节内容 - 章节不存在")
    void testGetChapterContentNotFound() throws Exception {
        when(chapterService.getChapterContent(eq(999L), any()))
                .thenThrow(new BizException(com.novel.common.enums.ErrorCode.CHAPTER_NOT_FOUND));

        mockMvc.perform(get("/novels/{novelId}/chapters/{id}", TEST_NOVEL_ID, 999L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(3001));
    }

    @Test
    @DisplayName("获取章节内容 - 章节已下架")
    void testGetChapterContentOffline() throws Exception {
        when(chapterService.getChapterContent(eq(3L), any()))
                .thenThrow(new BizException(com.novel.common.enums.ErrorCode.CHAPTER_OFFLINE));

        mockMvc.perform(get("/novels/{novelId}/chapters/{id}", TEST_NOVEL_ID, 3L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(3002));
    }

    @Test
    @DisplayName("获取章节内容 - 章节待审核")
    void testGetChapterContentPendingReview() throws Exception {
        when(chapterService.getChapterContent(eq(4L), any()))
                .thenThrow(new BizException(com.novel.common.enums.ErrorCode.CHAPTER_PENDING_REVIEW));

        mockMvc.perform(get("/novels/{novelId}/chapters/{id}", TEST_NOVEL_ID, 4L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(3003));
    }
}