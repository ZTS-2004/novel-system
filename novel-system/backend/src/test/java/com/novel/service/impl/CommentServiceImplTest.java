package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.common.enums.ErrorCode;
import com.novel.entity.Comment;
import com.novel.entity.CommentLike;
import com.novel.entity.Novel;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.CommentLikeMapper;
import com.novel.mapper.CommentMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.NotificationService;
import com.novel.util.MybatisPlusTestHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    @Mock
    private CommentMapper commentMapper;

    @Mock
    private CommentLikeMapper commentLikeMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private CommentServiceImpl commentService;

    private User testUser;
    private User otherUser;
    private Novel testNovel;
    private Comment testComment;

    @BeforeAll
    static void initMybatisPlusCache() {
        MybatisPlusTestHelper.initCache();
    }

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPenName("测试笔名");
        testUser.setRole(0);

        otherUser = new User();
        otherUser.setId(2L);
        otherUser.setUsername("otheruser");
        otherUser.setPenName("其他笔名");
        otherUser.setRole(0);

        testNovel = new Novel();
        testNovel.setId(1L);
        testNovel.setTitle("测试小说");
        testNovel.setAuthorId(100L);

        testComment = new Comment();
        testComment.setId(1L);
        testComment.setNovelId(1L);
        testComment.setUserId(1L);
        testComment.setContent("这是一条测试评论");
        testComment.setLikeCount(5);
        testComment.setStatus(1);
        testComment.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("发表评论 - 成功")
    void testAddCommentSuccess() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.insert(any(Comment.class))).thenReturn(1);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        assertDoesNotThrow(() -> commentService.addComment(1L, 1L, "这是一条测试评论", null));
        verify(commentMapper).insert(any(Comment.class));
    }

    @Test
    @DisplayName("发表评论 - 内容超过1000字")
    void testAddCommentTooLong() {
        StringBuilder longContent = new StringBuilder();
        for (int i = 0; i < 1001; i++) {
            longContent.append("字");
        }

        BizException exception = assertThrows(BizException.class,
                () -> commentService.addComment(1L, 1L, longContent.toString(), null));

        assertEquals(ErrorCode.VALIDATION_ERROR.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("删除评论 - 非作者无权删除")
    void testDeleteCommentByNonOwner() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(userMapper.selectById(2L)).thenReturn(otherUser);

        Novel commentNovel = new Novel();
        commentNovel.setId(1L);
        commentNovel.setAuthorId(200L);
        when(novelMapper.selectById(1L)).thenReturn(commentNovel);

        BizException exception = assertThrows(BizException.class,
                () -> commentService.deleteComment(2L, 1L));

        assertEquals(ErrorCode.COMMENT_CANNOT_DELETE.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("删除评论 - 评论不存在")
    void testDeleteCommentNotFound() {
        when(commentMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class,
                () -> commentService.deleteComment(1L, 999L));

        assertEquals(ErrorCode.COMMENT_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("点赞评论 - 成功")
    void testLikeCommentSuccess() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(commentLikeMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(commentLikeMapper.insert(any(CommentLike.class))).thenReturn(1);
        when(userMapper.selectById(2L)).thenReturn(otherUser);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);

        assertDoesNotThrow(() -> commentService.likeComment(2L, 1L));
        verify(commentLikeMapper).insert(any(CommentLike.class));
    }

    @Test
    @DisplayName("取消点赞 - 成功")
    void testCancelLikeComment() {
        CommentLike existingLike = new CommentLike();
        existingLike.setId(1L);
        existingLike.setCommentId(1L);
        existingLike.setUserId(2L);

        when(commentLikeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingLike);
        when(commentMapper.selectById(1L)).thenReturn(testComment);

        assertDoesNotThrow(() -> commentService.unlikeComment(2L, 1L));
        verify(commentLikeMapper).deleteById(1L);
    }

    @Test
    @DisplayName("取消点赞 - 未点赞过")
    void testCancelLikeCommentNotLiked() {
        when(commentLikeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        BizException exception = assertThrows(BizException.class,
                () -> commentService.unlikeComment(2L, 1L));

        assertEquals(ErrorCode.COMMENT_NOT_LIKED.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("获取评论列表 - 分页查询成功")
    void testGetCommentsWithPagination() {
        Page<Comment> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Collections.singletonList(testComment));
        mockPage.setTotal(1);

        when(commentMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);
        lenient().when(commentMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        lenient().when(userMapper.selectById(1L)).thenReturn(testUser);

        PageResult<com.novel.vo.CommentVO> result = commentService.getComments(1L, 1, 10, "desc", null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("获取评论列表 - 空列表")
    void testGetCommentsEmpty() {
        Page<Comment> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Collections.emptyList());
        mockPage.setTotal(0);

        when(commentMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);

        PageResult<com.novel.vo.CommentVO> result = commentService.getComments(999L, 1, 10, "desc", null);

        assertNotNull(result);
        assertTrue(result.getRecords().isEmpty());
    }

    @Test
    @DisplayName("发表评论 - 未登录")
    void testAddCommentNotLogin() {
        BizException exception = assertThrows(BizException.class,
                () -> commentService.addComment(null, 1L, "测试内容", null));

        assertEquals(ErrorCode.UNAUTHORIZED.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("发表评论 - 内容为空")
    void testAddCommentEmptyContent() {
        BizException exception = assertThrows(BizException.class,
                () -> commentService.addComment(1L, 1L, "", null));

        assertEquals(ErrorCode.VALIDATION_ERROR.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("发表评论 - 小说不存在")
    void testAddCommentNovelNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class,
                () -> commentService.addComment(1L, 999L, "测试内容", null));

        assertEquals(ErrorCode.NOVEL_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("点赞评论 - 已点赞过")
    void testLikeCommentAlreadyLiked() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(commentLikeMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        BizException exception = assertThrows(BizException.class,
                () -> commentService.likeComment(2L, 1L));

        assertEquals(ErrorCode.COMMENT_ALREADY_LIKED.getCode(), exception.getCode());
    }
}
