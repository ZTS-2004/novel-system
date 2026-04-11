package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.exception.BizException;
import com.novel.exception.GlobalExceptionHandler;
import com.novel.service.NovelService;
import com.novel.vo.NovelDetailVO;
import com.novel.vo.NovelVO;
import com.novel.vo.ShelveCheckResultVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class NovelControllerTest {

    private MockMvc mockMvc;

    @Mock
    private NovelService novelService;

    @InjectMocks
    private NovelController novelController;

    private String authToken;
    private static final Long TEST_USER_ID = 1L;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(novelController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        authToken = "test-jwt-token";
    }

    @Test
    @DisplayName("获取小说列表 - 成功")
    void testGetNovelListSuccess() throws Exception {
        java.util.List<NovelVO> novels = Arrays.asList(
                NovelVO.builder().id(1L).title("斗破苍穹").authorName("天蚕土豆").category("玄幻").build(),
                NovelVO.builder().id(2L).title("完美世界").authorName("辰东").category("玄幻").build()
        );
        PageResult<NovelVO> pageResult = new PageResult<>(novels, 100L, 1, 20);

        when(novelService.getNovelList(eq(1), eq(20), any(), any())).thenReturn(pageResult);

        mockMvc.perform(get("/novels")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.records.length()").value(2))
                .andExpect(jsonPath("$.data.records[0].title").value("斗破苍穹"));
    }

    @Test
    @DisplayName("获取小说列表 - 分页测试")
    void testGetNovelListWithPagination() throws Exception {
        java.util.List<NovelVO> novels = Arrays.asList(
                NovelVO.builder().id(3L).title("遮天").authorName("辰东").category("玄幻").build()
        );
        PageResult<NovelVO> pageResult = new PageResult<>(novels, 100L, 2, 20);

        when(novelService.getNovelList(eq(2), eq(20), any(), any())).thenReturn(pageResult);

        mockMvc.perform(get("/novels")
                        .param("page", "2")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.page").value(2));
    }

    @Test
    @DisplayName("获取小说详情 - 成功")
    void testGetNovelDetailSuccess() throws Exception {
        NovelDetailVO novelDetail = NovelDetailVO.builder()
                .id(1L).title("斗破苍穹").authorName("天蚕土豆")
                .intro("这是一个关于修炼的故事...")
                .category("玄幻").status(1)
                .wordCount(5000000).latestChapterOrder(1500)
                .isPurchased(false).build();

        when(novelService.getNovelDetail(eq(1L), any())).thenReturn(novelDetail);

        mockMvc.perform(get("/novels/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("斗破苍穹"));
    }

    @Test
    @DisplayName("获取小说详情 - 小说不存在")
    void testGetNovelDetailNotFound() throws Exception {
        when(novelService.getNovelDetail(eq(999L), any()))
                .thenThrow(new BizException(com.novel.common.enums.ErrorCode.NOVEL_NOT_FOUND));

        mockMvc.perform(get("/novels/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(2001));
    }

    @Test
    @DisplayName("检查上架条件 - 可以上架")
    void testCheckShelveCanShelve() throws Exception {
        ShelveCheckResultVO shelveCheckResult = ShelveCheckResultVO.builder()
                .canShelve(true)
                .totalChapterCount(100)
                .approvedChapterCount(50)
                .pendingChapterCount(30)
                .rejectedChapterCount(20).build();

        when(novelService.checkShelve(1L)).thenReturn(shelveCheckResult);

        mockMvc.perform(get("/novels/1/check-shelve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.canShelve").value(true));
    }

    @Test
    @DisplayName("检查上架条件 - 不可以上架")
    void testCheckShelveCannotShelve() throws Exception {
        ShelveCheckResultVO shelveCheckResult = ShelveCheckResultVO.builder()
                .canShelve(false)
                .totalChapterCount(100)
                .approvedChapterCount(10)
                .pendingChapterCount(30)
                .rejectedChapterCount(60).build();

        when(novelService.checkShelve(2L)).thenReturn(shelveCheckResult);

        mockMvc.perform(get("/novels/2/check-shelve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.canShelve").value(false));
    }
}