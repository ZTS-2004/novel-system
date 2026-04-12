package com.novel.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.novel.common.PageResult;
import com.novel.exception.BizException;
import com.novel.exception.GlobalExceptionHandler;
import com.novel.service.CommentService;
import com.novel.vo.CommentVO;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CommentControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private CommentService commentService;

    @InjectMocks
    private CommentController commentController;

    private static final Long TEST_USER_ID = 1L;
    private static final Long TEST_NOVEL_ID = 10L;
    private static final Long TEST_COMMENT_ID = 100L;

    private CommentVO testCommentVO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(commentController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        testCommentVO = CommentVO.builder()
                .id(TEST_COMMENT_ID)
                .novelId(TEST_NOVEL_ID)
                .userId(TEST_USER_ID)
                .content("很好看的小说")
                .likeCount(5)
                .createTime(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("添加评论 - 成功")
    void testAddCommentSuccess() throws Exception {
        CommentController.AddCommentRequest request = new CommentController.AddCommentRequest();
        request.setContent("很好看的小说");

        mockMvc.perform(post("/novels/{novelId}/comments", TEST_NOVEL_ID)
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(201));

        verify(commentService).addComment(TEST_USER_ID, TEST_NOVEL_ID, "很好看的小说", null);
    }

    @Test
    @DisplayName("添加评论 - 回复评论")
    void testAddCommentReply() throws Exception {
        CommentController.AddCommentRequest request = new CommentController.AddCommentRequest();
        request.setContent("回复内容");
        request.setParentId(50L);

        mockMvc.perform(post("/novels/{novelId}/comments", TEST_NOVEL_ID)
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(201));

        verify(commentService).addComment(TEST_USER_ID, TEST_NOVEL_ID, "回复内容", 50L);
    }

    @Test
    @DisplayName("添加评论 - 未登录")
    void testAddCommentNotLogin() throws Exception {
        CommentController.AddCommentRequest request = new CommentController.AddCommentRequest();
        request.setContent("评论内容");

        mockMvc.perform(post("/novels/{novelId}/comments", TEST_NOVEL_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("添加评论 - 内容为空")
    void testAddCommentEmptyContent() throws Exception {
        CommentController.AddCommentRequest request = new CommentController.AddCommentRequest();
        request.setContent("");

        mockMvc.perform(post("/novels/{novelId}/comments", TEST_NOVEL_ID)
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("删除评论 - 成功")
    void testDeleteCommentSuccess() throws Exception {
        mockMvc.perform(delete("/novels/{novelId}/comments/{commentId}", TEST_NOVEL_ID, TEST_COMMENT_ID)
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk());

        verify(commentService).deleteComment(TEST_USER_ID, TEST_COMMENT_ID);
    }

    @Test
    @DisplayName("删除评论 - 未登录")
    void testDeleteCommentNotLogin() throws Exception {
        mockMvc.perform(delete("/novels/{novelId}/comments/{commentId}", TEST_NOVEL_ID, TEST_COMMENT_ID))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("删除评论 - 无权限")
    void testDeleteCommentNoPermission() throws Exception {
        doThrow(new BizException(403, "无权删除该评论")).when(commentService).deleteComment(TEST_USER_ID, TEST_COMMENT_ID);

        mockMvc.perform(delete("/novels/{novelId}/comments/{commentId}", TEST_NOVEL_ID, TEST_COMMENT_ID)
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("更新评论 - 成功")
    void testUpdateCommentSuccess() throws Exception {
        CommentController.UpdateCommentRequest request = new CommentController.UpdateCommentRequest();
        request.setContent("更新后的评论");

        mockMvc.perform(put("/novels/{novelId}/comments/{commentId}", TEST_NOVEL_ID, TEST_COMMENT_ID)
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(commentService).updateComment(TEST_USER_ID, TEST_COMMENT_ID, "更新后的评论");
    }

    @Test
    @DisplayName("点赞评论 - 成功")
    void testLikeCommentSuccess() throws Exception {
        mockMvc.perform(post("/novels/{novelId}/comments/{commentId}/like", TEST_NOVEL_ID, TEST_COMMENT_ID)
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk());

        verify(commentService).likeComment(TEST_USER_ID, TEST_COMMENT_ID);
    }

    @Test
    @DisplayName("点赞评论 - 未登录")
    void testLikeCommentNotLogin() throws Exception {
        mockMvc.perform(post("/novels/{novelId}/comments/{commentId}/like", TEST_NOVEL_ID, TEST_COMMENT_ID))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("取消点赞 - 成功")
    void testUnlikeCommentSuccess() throws Exception {
        mockMvc.perform(delete("/novels/{novelId}/comments/{commentId}/like", TEST_NOVEL_ID, TEST_COMMENT_ID)
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk());

        verify(commentService).unlikeComment(TEST_USER_ID, TEST_COMMENT_ID);
    }

    @Test
    @DisplayName("获取评论列表 - 成功")
    void testGetCommentsSuccess() throws Exception {
        PageResult<CommentVO> pageResult = new PageResult<>(Arrays.asList(testCommentVO), 1L, 1, 20);
        when(commentService.getComments(eq(TEST_NOVEL_ID), eq(1), eq(20), eq("desc"), any())).thenReturn(pageResult);

        mockMvc.perform(get("/novels/{novelId}/comments", TEST_NOVEL_ID)
                        .param("page", "1")
                        .param("size", "20")
                        .param("sort", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records[0].content").value("很好看的小说"));
    }

    @Test
    @DisplayName("获取评论列表 - 按热度排序")
    void testGetCommentsSortByHot() throws Exception {
        PageResult<CommentVO> pageResult = new PageResult<>(Arrays.asList(testCommentVO), 1L, 1, 20);
        when(commentService.getComments(eq(TEST_NOVEL_ID), eq(1), eq(20), eq("hot"), any())).thenReturn(pageResult);

        mockMvc.perform(get("/novels/{novelId}/comments", TEST_NOVEL_ID)
                        .param("sort", "hot"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("获取评论详情 - 成功")
    void testGetCommentByIdSuccess() throws Exception {
        when(commentService.getCommentById(TEST_COMMENT_ID)).thenReturn(testCommentVO);

        mockMvc.perform(get("/novels/{novelId}/comments/{commentId}", TEST_NOVEL_ID, TEST_COMMENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").value("很好看的小说"));
    }

    @Test
    @DisplayName("获取评论回复 - 成功")
    void testGetCommentRepliesSuccess() throws Exception {
        CommentVO replyVO = CommentVO.builder()
                .id(200L)
                .content("回复内容")
                .parentId(TEST_COMMENT_ID)
                .build();

        when(commentService.getRepliesByParentId(TEST_COMMENT_ID, 1, 20)).thenReturn(Arrays.asList(replyVO));

        mockMvc.perform(get("/novels/{novelId}/comments/{commentId}/replies", TEST_NOVEL_ID, TEST_COMMENT_ID)
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].content").value("回复内容"));
    }

    @Test
    @DisplayName("获取评论回复 - 空列表")
    void testGetCommentRepliesEmpty() throws Exception {
        when(commentService.getRepliesByParentId(TEST_COMMENT_ID, 1, 20)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/novels/{novelId}/comments/{commentId}/replies", TEST_NOVEL_ID, TEST_COMMENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }
}
