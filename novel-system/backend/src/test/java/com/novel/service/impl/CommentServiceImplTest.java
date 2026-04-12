package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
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
        // 初始化测试用户（评论作者）
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPenName("测试笔名");
        testUser.setRole(0);

        // 初始化其他用户（非评论作者）
        otherUser = new User();
        otherUser.setId(2L);
        otherUser.setUsername("otheruser");
        otherUser.setPenName("其他笔名");
        otherUser.setRole(0);

        // 初始化测试小说
        testNovel = new Novel();
        testNovel.setId(1L);
        testNovel.setTitle("测试小说");
        testNovel.setAuthorId(100L);

        // 初始化测试评论
        testComment = new Comment();
        testComment.setId(1L);
        testComment.setNovelId(1L);
        testComment.setUserId(1L);
        testComment.setContent("这是一条测试评论");
        testComment.setLikeCount(5);
        testComment.setStatus(1);
        testComment.setCreateTime(LocalDateTime.now());
    }

    // ==================== 测试场景 1: 成功发表评论 ====================

    @Test
    @DisplayName("发表评论 - 成功")
    void testAddCommentSuccess() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.insert(any(Comment.class))).thenReturn(1);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        assertDoesNotThrow(() -> {
            commentService.addComment(1L, 1L, "这是一条测试评论", null);
        });

        verify(commentMapper).insert(any(Comment.class));
        verify(notificationService).sendNotification(
            eq(100L),
            eq("COMMENT"),
            eq("收到新评论"),
            anyString(),
            eq(1L),
            eq("NOVEL")
        );
    }

    // ==================== 测试场景 2: 评论内容超长 ====================

    @Test
    @DisplayName("发表评论 - 内容超过1000字")
    void testAddCommentTooLong() {
        StringBuilder longContent = new StringBuilder();
        for (int i = 0; i < 1001; i++) {
            longContent.append("字");
        }

        BizException exception = assertThrows(BizException.class, () -> {
            commentService.addComment(1L, 1L, longContent.toString(), null);
        });

        assertEquals(400, exception.getCode());
        assertTrue(exception.getMessage().contains("1000"));
        verify(commentMapper, never()).insert(any(Comment.class));
    }

    // ==================== 测试场景 3: 非作者删除评论权限校验 ====================

    @Test
    @DisplayName("删除评论 - 非作者无权删除")
    void testDeleteCommentByNonOwner() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(userMapper.selectById(2L)).thenReturn(otherUser);
        
        Novel commentNovel = new Novel();
        commentNovel.setId(1L);
        commentNovel.setAuthorId(200L); // 作者ID不是2L
        when(novelMapper.selectById(1L)).thenReturn(commentNovel);

        BizException exception = assertThrows(BizException.class, () -> {
            commentService.deleteComment(2L, 1L);
        });

        assertEquals(403, exception.getCode());
        assertEquals("无权删除此评论", exception.getMessage());
        verify(commentMapper, never()).updateById(any(Comment.class));
    }

    @Test
    @DisplayName("删除评论 - 评论不存在")
    void testDeleteCommentNotFound() {
        when(commentMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            commentService.deleteComment(1L, 999L);
        });

        assertEquals(400, exception.getCode());
        assertEquals("评论不存在", exception.getMessage());
    }

    // ==================== 测试场景 4: 点赞成功 ====================

    @Test
    @DisplayName("点赞评论 - 成功")
    void testLikeCommentSuccess() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(commentLikeMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(commentLikeMapper.insert(any(CommentLike.class))).thenReturn(1);
        when(userMapper.selectById(2L)).thenReturn(otherUser);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);

        assertDoesNotThrow(() -> {
            commentService.likeComment(2L, 1L);
        });

        verify(commentLikeMapper).insert(any(CommentLike.class));
        verify(commentMapper).updateById(any(Comment.class));
        verify(notificationService).sendNotification(
            eq(1L),
            eq("COMMENT_LIKE"),
            eq("收到点赞通知"),
            anyString(),
            eq(1L),
            eq("NOVEL")
        );
    }

    // ==================== 测试场景 5: 取消点赞 ====================

    @Test
    @DisplayName("取消点赞 - 成功")
    void testCancelLikeComment() {
        CommentLike existingLike = new CommentLike();
        existingLike.setId(1L);
        existingLike.setCommentId(1L);
        existingLike.setUserId(2L);

        when(commentLikeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingLike);
        when(commentMapper.selectById(1L)).thenReturn(testComment);

        assertDoesNotThrow(() -> {
            commentService.unlikeComment(2L, 1L);
        });

        verify(commentLikeMapper).deleteById(1L);
        verify(commentMapper).updateById(any(Comment.class));
    }

    @Test
    @DisplayName("取消点赞 - 未点赞过")
    void testCancelLikeCommentNotLiked() {
        when(commentLikeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            commentService.unlikeComment(2L, 1L);
        });

        assertEquals(400, exception.getCode());
        assertEquals("未点赞过此评论", exception.getMessage());
    }

    // ==================== 测试场景 6: 评论分页列表 ====================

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
        assertEquals(1, result.getTotal());
        assertEquals("这是一条测试评论", result.getRecords().get(0).getContent());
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
        assertEquals(0, result.getTotal());
    }

    // ==================== 补充边界测试场景 ====================

    @Test
    @DisplayName("发表评论 - 未登录")
    void testAddCommentNotLogin() {
        BizException exception = assertThrows(BizException.class, () -> {
            commentService.addComment(null, 1L, "测试内容", null);
        });

        assertEquals(401, exception.getCode());
        assertEquals("请先登录", exception.getMessage());
    }

    @Test
    @DisplayName("发表评论 - 内容为空")
    void testAddCommentEmptyContent() {
        BizException exception = assertThrows(BizException.class, () -> {
            commentService.addComment(1L, 1L, "", null);
        });

        assertEquals(400, exception.getCode());
        assertEquals("评论内容不能为空", exception.getMessage());
    }

    @Test
    @DisplayName("发表评论 - 小说不存在")
    void testAddCommentNovelNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            commentService.addComment(1L, 999L, "测试内容", null);
        });

        assertEquals(4005, exception.getCode());
        assertEquals("小说不存在", exception.getMessage());
    }

    @Test
    @DisplayName("点赞评论 - 已点赞过")
    void testLikeCommentAlreadyLiked() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(commentLikeMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        BizException exception = assertThrows(BizException.class, () -> {
            commentService.likeComment(2L, 1L);
        });

        assertEquals(400, exception.getCode());
        assertEquals("已点赞过此评论", exception.getMessage());
        verify(commentLikeMapper, never()).insert(any(CommentLike.class));
    }
}
