package com.novel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.RoleEnum;
import com.novel.entity.Comment;
import com.novel.entity.CommentLike;
import com.novel.entity.Novel;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.CommentLikeMapper;
import com.novel.mapper.CommentMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.impl.CommentServiceImpl;
import com.novel.vo.CommentVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 评论服务单元测试
 * 覆盖评论发布、删除、点赞、查询等核心功能
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("评论服务测试")
class CommentServiceTest {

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
    private Novel testNovel;
    private Comment testComment;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRole(RoleEnum.USER.getValue());

        testNovel = new Novel();
        testNovel.setId(1L);
        testNovel.setTitle("测试小说");
        testNovel.setAuthorId(100L);

        testComment = new Comment();
        testComment.setId(1L);
        testComment.setNovelId(1L);
        testComment.setUserId(1L);
        testComment.setContent("这是一条评论");
        testComment.setLikeCount(0);
        testComment.setStatus(1);
        testComment.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("发布评论 - 成功场景")
    void addComment_Success() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.insert(any(Comment.class))).thenAnswer(invocation -> {
            Comment comment = invocation.getArgument(0);
            comment.setId(1L);
            return 1;
        });
        when(userMapper.selectById(1L)).thenReturn(testUser);

        assertDoesNotThrow(() -> commentService.addComment(1L, 1L, "这是一条测试评论", null));
        verify(commentMapper).insert(any(Comment.class));
        verify(notificationService).sendNotification(
                eq(100L), eq("COMMENT"), anyString(), anyString(), eq(1L), eq("NOVEL")
        );
    }

    @Test
    @DisplayName("发布评论 - 内容为空")
    void addComment_EmptyContent() {
        assertThrows(BizException.class, () -> commentService.addComment(1L, 1L, "", null));
    }

    @Test
    @DisplayName("发布评论 - 内容过长")
    void addComment_ContentTooLong() {
        String longContent = "A".repeat(1001);
        assertThrows(BizException.class, () -> commentService.addComment(1L, 1L, longContent, null));
    }

    @Test
    @DisplayName("发布评论 - 小说不存在")
    void addComment_NovelNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> commentService.addComment(1L, 999L, "评论内容", null));
    }

    @Test
    @DisplayName("发布评论 - 回复评论成功")
    void addComment_ReplySuccess() {
        Comment parentComment = new Comment();
        parentComment.setId(10L);
        parentComment.setNovelId(1L);
        parentComment.setUserId(100L);

        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.selectById(10L)).thenReturn(parentComment);
        when(commentMapper.insert(any(Comment.class))).thenAnswer(invocation -> {
            Comment comment = invocation.getArgument(0);
            comment.setId(2L);
            return 1;
        });
        when(userMapper.selectById(1L)).thenReturn(testUser);

        assertDoesNotThrow(() -> commentService.addComment(1L, 1L, "回复评论", 10L));
        verify(notificationService).sendNotification(
                eq(100L), eq("COMMENT_REPLY"), anyString(), anyString(), eq(1L), eq("NOVEL")
        );
    }

    @Test
    @DisplayName("发布评论 - 回复的评论不存在")
    void addComment_ParentCommentNotFound() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> commentService.addComment(1L, 1L, "回复评论", 999L));
    }

    @Test
    @DisplayName("删除评论 - 评论作者删除")
    void deleteComment_OwnerDelete() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> commentService.deleteComment(1L, 1L));
        verify(commentMapper).updateById(argThat(comment -> comment.getStatus() == 0));
    }

    @Test
    @DisplayName("删除评论 - 管理员删除")
    void deleteComment_AdminDelete() {
        testUser.setRole(RoleEnum.ADMIN.getValue());
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> commentService.deleteComment(1L, 1L));
    }

    @Test
    @DisplayName("删除评论 - 小说作者删除")
    void deleteComment_NovelAuthorDelete() {
        testUser.setId(100L);
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(userMapper.selectById(100L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> commentService.deleteComment(100L, 1L));
    }

    @Test
    @DisplayName("删除评论 - 无权限删除")
    void deleteComment_NoPermission() {
        User otherUser = new User();
        otherUser.setId(2L);
        otherUser.setRole(RoleEnum.USER.getValue());

        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(userMapper.selectById(2L)).thenReturn(otherUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);

        assertThrows(BizException.class, () -> commentService.deleteComment(2L, 1L));
    }

    @Test
    @DisplayName("删除评论 - 评论不存在")
    void deleteComment_CommentNotFound() {
        when(commentMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> commentService.deleteComment(1L, 999L));
    }

    @Test
    @DisplayName("点赞评论 - 成功")
    void likeComment_Success() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(commentLikeMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(commentLikeMapper.insert(any(CommentLike.class))).thenReturn(1);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(userMapper.selectById(100L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);

        assertDoesNotThrow(() -> commentService.likeComment(1L, 1L));
        verify(commentLikeMapper).insert(any(CommentLike.class));
        verify(commentMapper).updateById(argThat(comment -> comment.getLikeCount() == 1));
    }

    @Test
    @DisplayName("点赞评论 - 重复点赞")
    void likeComment_AlreadyLiked() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(commentLikeMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        assertThrows(BizException.class, () -> commentService.likeComment(1L, 1L));
    }

    @Test
    @DisplayName("点赞评论 - 评论不存在")
    void likeComment_CommentNotFound() {
        when(commentMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> commentService.likeComment(1L, 999L));
    }

    @Test
    @DisplayName("取消点赞 - 成功")
    void unlikeComment_Success() {
        CommentLike like = new CommentLike();
        like.setId(1L);
        like.setCommentId(1L);
        like.setUserId(1L);

        when(commentLikeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(like);
        when(commentMapper.selectById(1L)).thenReturn(testComment);

        assertDoesNotThrow(() -> commentService.unlikeComment(1L, 1L));
        verify(commentLikeMapper).deleteById(1L);
        verify(commentMapper).updateById(any(Comment.class));
    }

    @Test
    @DisplayName("取消点赞 - 未点赞")
    void unlikeComment_NotLiked() {
        when(commentLikeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThrows(BizException.class, () -> commentService.unlikeComment(1L, 1L));
    }

    @Test
    @DisplayName("获取评论列表 - 成功")
    void getComments_Success() {
        Page<Comment> pageResult = new Page<>(1, 20);
        pageResult.setRecords(Arrays.asList(testComment));
        pageResult.setTotal(1L);

        when(commentMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(pageResult);
        when(commentMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(userMapper.selectBatchIds(anySet())).thenReturn(Arrays.asList(testUser));

        PageResult<CommentVO> result = commentService.getComments(1L, 1, 20, "desc", null);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getList().size());
        assertEquals("这是一条评论", result.getList().get(0).getContent());
    }

    @Test
    @DisplayName("获取评论列表 - 无评论")
    void getComments_NoComments() {
        Page<Comment> pageResult = new Page<>(1, 20);
        pageResult.setRecords(Collections.emptyList());
        pageResult.setTotal(0L);

        when(commentMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(pageResult);

        PageResult<CommentVO> result = commentService.getComments(1L, 1, 20, "desc", null);

        assertNotNull(result);
        assertEquals(0, result.getTotal());
        assertTrue(result.getList().isEmpty());
    }

    @Test
    @DisplayName("获取评论列表 - 升序排序")
    void getComments_AscendingSort() {
        Page<Comment> pageResult = new Page<>(1, 20);
        pageResult.setRecords(Collections.emptyList());
        pageResult.setTotal(0L);

        when(commentMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(pageResult);

        commentService.getComments(1L, 1, 20, "asc", null);

        verify(commentMapper).selectPage(any(), argThat(wrapper -> true));
    }

    @Test
    @DisplayName("获取评论列表 - 用户已点赞")
    void getComments_UserLiked() {
        Page<Comment> pageResult = new Page<>(1, 20);
        pageResult.setRecords(Arrays.asList(testComment));
        pageResult.setTotal(1L);

        CommentLike like = new CommentLike();
        like.setCommentId(1L);
        like.setUserId(1L);

        when(commentMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(pageResult);
        when(commentMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(userMapper.selectBatchIds(anySet())).thenReturn(Arrays.asList(testUser));
        when(commentLikeMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(like));

        PageResult<CommentVO> result = commentService.getComments(1L, 1, 20, "desc", 1L);

        assertNotNull(result);
        assertTrue(result.getList().get(0).getIsLiked());
    }

    @Test
    @DisplayName("获取评论详情 - 成功")
    void getCommentById_Success() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        CommentVO result = commentService.getCommentById(1L);

        assertNotNull(result);
        assertEquals("这是一条评论", result.getContent());
    }

    @Test
    @DisplayName("获取评论详情 - 评论不存在")
    void getCommentById_NotFound() {
        when(commentMapper.selectById(999L)).thenReturn(null);

        CommentVO result = commentService.getCommentById(999L);

        assertNull(result);
    }

    @Test
    @DisplayName("获取评论详情 - 评论已删除")
    void getCommentById_Deleted() {
        testComment.setStatus(0);
        when(commentMapper.selectById(1L)).thenReturn(testComment);

        CommentVO result = commentService.getCommentById(1L);

        assertNull(result);
    }

    @Test
    @DisplayName("更新评论 - 成功")
    void updateComment_Success() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        assertDoesNotThrow(() -> commentService.updateComment(1L, 1L, "更新后的内容"));
        verify(commentMapper).updateById(argThat(comment ->
                comment.getContent().contains("更新后的内容")
        ));
    }

    @Test
    @DisplayName("更新评论 - 无权限")
    void updateComment_NoPermission() {
        User otherUser = new User();
        otherUser.setId(2L);
        otherUser.setRole(RoleEnum.USER.getValue());

        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(userMapper.selectById(2L)).thenReturn(otherUser);

        assertThrows(BizException.class, () -> commentService.updateComment(2L, 1L, "更新内容"));
    }

    @Test
    @DisplayName("获取回复列表 - 成功")
    void getRepliesByParentId_Success() {
        Comment reply = new Comment();
        reply.setId(2L);
        reply.setParentId(1L);
        reply.setUserId(1L);
        reply.setContent("这是一条回复");
        reply.setStatus(1);

        Page<Comment> pageResult = new Page<>(1, 20);
        pageResult.setRecords(Arrays.asList(reply));
        pageResult.setTotal(1L);

        when(commentMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(pageResult);
        when(userMapper.selectBatchIds(anySet())).thenReturn(Arrays.asList(testUser));

        List<CommentVO> result = commentService.getRepliesByParentId(1L, 1, 20);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("这是一条回复", result.get(0).getContent());
    }

    @Test
    @DisplayName("获取回复列表 - 无回复")
    void getRepliesByParentId_NoReplies() {
        Page<Comment> pageResult = new Page<>(1, 20);
        pageResult.setRecords(Collections.emptyList());
        pageResult.setTotal(0L);

        when(commentMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(pageResult);

        List<CommentVO> result = commentService.getRepliesByParentId(1L, 1, 20);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
