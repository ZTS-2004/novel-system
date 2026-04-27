package com.novel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.RoleEnum;
import com.novel.common.enums.StatusEnum;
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
import com.novel.service.NotificationService;
import com.novel.utils.HtmlUtils;
import com.novel.vo.CommentVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("评论服务单元测试 - 验证评论发表、删除、列表等功能")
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
    private User testAuthor;
    private Novel testNovel;
    private Comment testComment;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPenName("读者甲");
        testUser.setRole(RoleEnum.USER.getValue());
        testUser.setAvatar("/avatars/user.jpg");

        testAuthor = new User();
        testAuthor.setId(2L);
        testAuthor.setUsername("author");
        testAuthor.setPenName("作者君");
        testAuthor.setRole(RoleEnum.AUTHOR.getValue());

        testNovel = new Novel();
        testNovel.setId(1L);
        testNovel.setTitle("测试小说");
        testNovel.setAuthorId(2L);

        testComment = new Comment();
        testComment.setId(1L);
        testComment.setNovelId(1L);
        testComment.setUserId(1L);
        testComment.setContent("这是一条测试评论");
        testComment.setLikeCount(0);
        testComment.setStatus(1);
        testComment.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("测试3.1: 发表正常评论-成功创建评论")
    void testAddComment_Success() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.insert(any(Comment.class))).thenReturn(1);

        assertDoesNotThrow(() -> {
            commentService.addComment(1L, 1L, "这是一条测试评论", null);
        });

        verify(commentMapper).insert(any(Comment.class));
        verify(notificationService, atLeastOnce()).sendNotification(anyLong(), anyString(), anyString(), anyString(), anyLong(), anyString());
    }

    @Test
    @DisplayName("测试3.2: 发表回复-成功创建回复并通知原评论者")
    void testAddComment_Reply_Success() {
        Comment parentComment = new Comment();
        parentComment.setId(2L);
        parentComment.setNovelId(1L);
        parentComment.setUserId(1L);
        parentComment.setContent("原评论");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.selectById(2L)).thenReturn(parentComment);
        when(commentMapper.insert(any(Comment.class))).thenReturn(1);

        assertDoesNotThrow(() -> {
            commentService.addComment(1L, 1L, "这是回复内容", 2L);
        });

        verify(commentMapper).insert(any(Comment.class));
        verify(notificationService).sendNotification(eq(1L), anyString(), anyString(), anyString(), anyLong(), anyString());
    }

    @Test
    @DisplayName("测试3.3: 未登录用户发表评论-抛出未授权异常")
    void testAddComment_NotLoggedIn_ThrowsException() {
        BizException exception = assertThrows(BizException.class, () -> {
            commentService.addComment(null, 1L, "评论内容", null);
        });

        assertEquals(ErrorCode.UNAUTHORIZED.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试3.4: 评论内容为空-抛出验证异常")
    void testAddComment_EmptyContent_ThrowsException() {
        BizException exception = assertThrows(BizException.class, () -> {
            commentService.addComment(1L, 1L, "", null);
        });

        assertEquals(ErrorCode.VALIDATION_ERROR.getCode(), exception.getCode());
        verify(commentMapper, never()).insert(any());
    }

    @Test
    @DisplayName("测试3.5: 评论内容过长(>1000字符)-抛出验证异常")
    void testAddComment_ContentTooLong_ThrowsException() {
        String longContent = "a".repeat(1001);

        BizException exception = assertThrows(BizException.class, () -> {
            commentService.addComment(1L, 1L, longContent, null);
        });

        assertEquals(ErrorCode.VALIDATION_ERROR.getCode(), exception.getCode());
        verify(commentMapper, never()).insert(any());
    }

    @Test
    @DisplayName("测试3.6: 对不存在的小说评论-抛出小说不存在异常")
    void testAddComment_NovelNotFound_ThrowsException() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            commentService.addComment(1L, 999L, "评论内容", null);
        });

        assertEquals(ErrorCode.NOVEL_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试3.7: 回复不存在的评论-抛出评论不存在异常")
    void testAddComment_ParentCommentNotFound_ThrowsException() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            commentService.addComment(1L, 1L, "回复内容", 999L);
        });

        assertEquals(ErrorCode.COMMENT_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试3.8: 回复不属于该小说的评论-抛出评论不存在异常")
    void testAddComment_ParentCommentNotBelongToNovel_ThrowsException() {
        Comment otherNovelComment = new Comment();
        otherNovelComment.setId(2L);
        otherNovelComment.setNovelId(2L);
        otherNovelComment.setUserId(1L);

        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.selectById(2L)).thenReturn(otherNovelComment);

        BizException exception = assertThrows(BizException.class, () -> {
            commentService.addComment(1L, 1L, "回复内容", 2L);
        });

        assertEquals(ErrorCode.COMMENT_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试3.9: 评论内容进行HTML转义-防止XSS攻击")
    void testAddComment_XSSPrevention_EscapesHtml() {
        String maliciousContent = "<script>alert('xss')</script>测试评论";
        String expectedContent = HtmlUtils.escapeHtml(maliciousContent);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.insert(any(Comment.class))).thenReturn(1);

        commentService.addComment(1L, 1L, maliciousContent, null);

        verify(commentMapper).insert(argThat(comment -> {
            return comment.getContent().equals(expectedContent) && !comment.getContent().contains("<script>");
        }));
    }

    @Test
    @DisplayName("测试3.10: 评论者删除自己的评论-成功删除")
    void testDeleteComment_ByOwner_Success() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.updateById(any(Comment.class))).thenReturn(1);

        assertDoesNotThrow(() -> {
            commentService.deleteComment(1L, 1L);
        });

        verify(commentMapper).updateById(any(Comment.class));
    }

    @Test
    @DisplayName("测试3.11: 管理员删除他人评论-成功删除")
    void testDeleteComment_ByAdmin_Success() {
        User admin = new User();
        admin.setId(3L);
        admin.setRole(RoleEnum.ADMIN.getValue());

        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(userMapper.selectById(3L)).thenReturn(admin);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.updateById(any(Comment.class))).thenReturn(1);

        assertDoesNotThrow(() -> {
            commentService.deleteComment(3L, 1L);
        });

        verify(commentMapper).updateById(any(Comment.class));
    }

    @Test
    @DisplayName("测试3.12: 作者删除自己小说下的评论-成功删除")
    void testDeleteComment_ByAuthor_Success() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(userMapper.selectById(2L)).thenReturn(testAuthor);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(commentMapper.updateById(any(Comment.class))).thenReturn(1);

        assertDoesNotThrow(() -> {
            commentService.deleteComment(2L, 1L);
        });

        verify(commentMapper).updateById(any(Comment.class));
    }

    @Test
    @DisplayName("测试3.13: 普通用户删除他人评论-抛出无权限异常")
    void testDeleteComment_ByOtherUser_ThrowsException() {
        User otherUser = new User();
        otherUser.setId(4L);
        otherUser.setRole(RoleEnum.USER.getValue());

        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(userMapper.selectById(4L)).thenReturn(otherUser);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);

        BizException exception = assertThrows(BizException.class, () -> {
            commentService.deleteComment(4L, 1L);
        });

        assertEquals(ErrorCode.COMMENT_CANNOT_DELETE.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试3.14: 删除不存在的评论-抛出评论不存在异常")
    void testDeleteComment_CommentNotFound_ThrowsException() {
        when(commentMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            commentService.deleteComment(1L, 999L);
        });

        assertEquals(ErrorCode.COMMENT_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试3.15: 获取小说评论列表-正常返回分页结果")
    void testGetNovelComments_ReturnsPagedResults() {
        List<Comment> comments = new ArrayList<>();
        comments.add(testComment);

        Page<Comment> pageResult = new Page<>(1, 10);
        pageResult.setRecords(comments);
        pageResult.setTotal(1L);

        when(commentMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(pageResult);
        when(userMapper.selectBatchIds(anyList())).thenReturn(new ArrayList<>() {{ add(testUser); }});

        Page<CommentVO> result = commentService.getNovelComments(1L, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("测试3.16: 获取小说评论列表-无评论时返回空列表")
    void testGetNovelComments_NoComments_ReturnsEmptyList() {
        Page<Comment> emptyPage = new Page<>(1, 10);
        emptyPage.setRecords(new ArrayList<>());
        emptyPage.setTotal(0L);

        when(commentMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(emptyPage);

        Page<CommentVO> result = commentService.getNovelComments(1L, 1, 10);

        assertNotNull(result);
        assertEquals(0, result.getRecords().size());
    }

    @Test
    @DisplayName("测试3.17: 评论点赞-成功增加点赞数")
    void testLikeComment_Success() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(commentLikeMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(commentLikeMapper.insert(any(CommentLike.class))).thenReturn(1);
        when(commentMapper.updateById(any(Comment.class))).thenReturn(1);

        assertDoesNotThrow(() -> {
            commentService.likeComment(2L, 1L);
        });

        verify(commentMapper).updateById(any(Comment.class));
    }

    @Test
    @DisplayName("测试3.18: 取消已点赞的评论-成功减少点赞数")
    void testUnlikeComment_Success() {
        CommentLike existingLike = new CommentLike();
        existingLike.setId(1L);
        existingLike.setUserId(2L);
        existingLike.setCommentId(1L);

        when(commentLikeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingLike);
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(commentLikeMapper.deleteById(1L)).thenReturn(1);
        when(commentMapper.updateById(any(Comment.class))).thenReturn(1);

        assertDoesNotThrow(() -> {
            commentService.unlikeComment(2L, 1L);
        });

        verify(commentMapper).updateById(any(Comment.class));
    }

    @Test
    @DisplayName("测试3.19: 管理员获取所有评论列表-包含已删除评论不显示")
    void testGetAllComments_AdminExcludesDeleted() {
        when(commentMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(new Page<>(1, 10));
        when(userMapper.selectBatchIds(anyList())).thenReturn(new ArrayList<>());

        commentService.getNovelComments(1L, 1, 10);

        verify(commentMapper).selectPage(any(Page.class), argThat(wrapper -> {
            LambdaQueryWrapper<Comment> w = (LambdaQueryWrapper<Comment>) wrapper;
            return w.getSqlSegment().contains("status");
        }));
    }

    @Test
    @DisplayName("测试3.17: 评论点赞-成功增加点赞数")
    void testLikeComment_Success() {
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(commentLikeMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(commentLikeMapper.insert(any(CommentLike.class))).thenReturn(1);
        when(commentMapper.updateById(any(Comment.class))).thenReturn(1);

        assertDoesNotThrow(() -> {
            commentService.likeComment(2L, 1L);
        });

        verify(commentMapper).updateById(any(Comment.class));
    }

    @Test
    @DisplayName("测试3.18: 取消已点赞的评论-成功减少点赞数")
    void testUnlikeComment_Success() {
        CommentLike existingLike = new CommentLike();
        existingLike.setId(1L);
        existingLike.setUserId(2L);
        existingLike.setCommentId(1L);

        when(commentLikeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingLike);
        when(commentMapper.selectById(1L)).thenReturn(testComment);
        when(commentLikeMapper.deleteById(1L)).thenReturn(1);
        when(commentMapper.updateById(any(Comment.class))).thenReturn(1);

        assertDoesNotThrow(() -> {
            commentService.unlikeComment(2L, 1L);
        });

        verify(commentMapper).updateById(any(Comment.class));
    }

    @Test
    @DisplayName("测试3.19: 管理员获取所有评论列表-包含已删除评论不显示")
    void testGetComments_AdminExcludesDeleted() {
        when(commentMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(new Page<>(1, 10));
        when(userMapper.selectBatchIds(anyList())).thenReturn(new ArrayList<>());

        commentService.getComments(1L, 1, 10, null, null);

        verify(commentMapper).selectPage(any(Page.class), argThat(wrapper -> {
            LambdaQueryWrapper<Comment> w = (LambdaQueryWrapper<Comment>) wrapper;
            return w.getSqlSegment().contains("status");
        }));
    }
}