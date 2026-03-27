package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.entity.Comment;
import com.novel.entity.CommentLike;
import com.novel.entity.Notification;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.CommentLikeMapper;
import com.novel.mapper.CommentMapper;
import com.novel.mapper.NotificationMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.CommentService;
import com.novel.utils.XssUtil;
import com.novel.vo.CommentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private CommentLikeMapper commentLikeMapper;

    @Autowired
    private NotificationMapper notificationMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public PageResult<CommentVO> getCommentsByNovelId(Long novelId, Integer page, Integer size, String sort, Long userId) {
        page = page == null ? 1 : page;
        size = size == null ? 20 : size;

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getNovelId, novelId)
                .eq(Comment::getStatus, 1)
                .isNull(Comment::getReplyTo);

        if ("hot".equals(sort)) {
            wrapper.orderByDesc(Comment::getLikes);
        } else {
            wrapper.orderByDesc(Comment::getCreateTime);
        }

        Page<Comment> commentPage = commentMapper.selectPage(new Page<>(page, size), wrapper);
        List<Comment> comments = commentPage.getRecords();

        List<CommentVO> vos = new ArrayList<>();
        for (Comment comment : comments) {
            CommentVO vo = toCommentVO(comment, userId);

            // 加载前3条回复
            LambdaQueryWrapper<Comment> replyWrapper = new LambdaQueryWrapper<>();
            replyWrapper.eq(Comment::getReplyTo, comment.getId())
                    .eq(Comment::getStatus, 1)
                    .orderByAsc(Comment::getCreateTime)
                    .last("LIMIT 3");
            List<Comment> replies = commentMapper.selectList(replyWrapper);
            List<CommentVO.CommentReplyVO> replyVos = replies.stream()
                    .map(r -> toReplyVO(r, userId))
                    .collect(Collectors.toList());
            vo.setReplies(replyVos);

            // 回复总数
            LambdaQueryWrapper<Comment> countWrapper = new LambdaQueryWrapper<>();
            countWrapper.eq(Comment::getReplyTo, comment.getId())
                    .eq(Comment::getStatus, 1);
            vo.setReplyCount(commentMapper.selectCount(countWrapper).intValue());

            vos.add(vo);
        }

        return PageResult.of(vos, commentPage.getTotal(), page, size);
    }

    @Override
    public CommentVO addComment(Long userId, String username, Long novelId, String content) {
        validateContent(content);

        String cleanContent = XssUtil.clean(content);
        if (username == null || username.isEmpty()) {
            User user = userMapper.selectById(userId);
            username = user != null ? user.getUsername() : "用户" + userId;
        }

        Comment comment = new Comment();
        comment.setNovelId(novelId);
        comment.setUserId(userId);
        comment.setUsername(username);
        comment.setContent(cleanContent.trim());
        comment.setLikes(0);
        comment.setStatus(1);
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        commentMapper.insert(comment);

        CommentVO vo = toCommentVO(comment, userId);
        vo.setReplies(new ArrayList<>());
        vo.setReplyCount(0);
        return vo;
    }

    @Override
    public CommentVO replyComment(Long userId, String username, Long novelId, Long commentId, String content) {
        validateContent(content);

        Comment parentComment = commentMapper.selectById(commentId);
        if (parentComment == null || !parentComment.getNovelId().equals(novelId)) {
            throw new BizException(5001, "评论不存在");
        }

        String cleanContent = XssUtil.clean(content);
        if (username == null || username.isEmpty()) {
            User user = userMapper.selectById(userId);
            username = user != null ? user.getUsername() : "用户" + userId;
        }

        Comment reply = new Comment();
        reply.setNovelId(novelId);
        reply.setUserId(userId);
        reply.setUsername(username);
        reply.setContent(cleanContent.trim());
        reply.setLikes(0);
        reply.setReplyTo(commentId);
        reply.setReplyToUsername(parentComment.getUsername());
        reply.setStatus(1);
        reply.setCreateTime(LocalDateTime.now());
        reply.setUpdateTime(LocalDateTime.now());
        commentMapper.insert(reply);

        // 通知被回复用户
        if (!userId.equals(parentComment.getUserId())) {
            Notification notification = new Notification();
            notification.setUserId(parentComment.getUserId());
            notification.setType("COMMENT_REPLY");
            notification.setTitle("收到新的回复");
            notification.setContent(username + " 回复了你的评论：" + cleanContent.trim().substring(0, Math.min(cleanContent.length(), 50)));
            notification.setRelatedId(commentId);
            notification.setRelatedType("COMMENT");
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());
            notificationMapper.insert(notification);
        }

        return toCommentVO(reply, userId);
    }

    @Override
    @Transactional
    public void deleteComment(Long userId, Long commentId, String role) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BizException(404, "评论不存在");
        }
        if (!comment.getUserId().equals(userId) && !"ADMIN".equals(role)) {
            throw new BizException(403, "无权删除此评论");
        }

        // 软删除评论
        comment.setStatus(0);
        comment.setUpdateTime(LocalDateTime.now());
        commentMapper.updateById(comment);

        // 如果是顶级评论，同时删除所有回复
        if (comment.getReplyTo() == null) {
            Comment update = new Comment();
            update.setStatus(0);
            update.setUpdateTime(LocalDateTime.now());
            LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Comment::getReplyTo, commentId)
                    .eq(Comment::getStatus, 1);
            commentMapper.update(update, wrapper);
        }
    }

    @Override
    @Transactional
    public Map<String, Object> toggleLike(Long commentId, Long userId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BizException(5001, "评论不存在");
        }

        LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommentLike::getCommentId, commentId)
                .eq(CommentLike::getUserId, userId);
        CommentLike existing = commentLikeMapper.selectOne(wrapper);

        boolean liked;
        if (existing != null) {
            // 取消点赞
            commentLikeMapper.deleteById(existing);
            comment.setLikes(Math.max(0, comment.getLikes() - 1));
            liked = false;
        } else {
            // 点赞
            CommentLike like = new CommentLike();
            like.setCommentId(commentId);
            like.setUserId(userId);
            like.setCreateTime(LocalDateTime.now());
            commentLikeMapper.insert(like);
            comment.setLikes(comment.getLikes() + 1);
            liked = true;
        }

        comment.setUpdateTime(LocalDateTime.now());
        commentMapper.updateById(comment);

        Map<String, Object> result = new HashMap<>();
        result.put("liked", liked);
        result.put("likes", comment.getLikes());
        return result;
    }

    @Override
    public PageResult<CommentVO.CommentReplyVO> getReplies(Long commentId, Integer page, Integer size, Long userId) {
        page = page == null ? 1 : page;
        size = size == null ? 10 : size;

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getReplyTo, commentId)
                .eq(Comment::getStatus, 1)
                .orderByAsc(Comment::getCreateTime);

        Page<Comment> replyPage = commentMapper.selectPage(new Page<>(page, size), wrapper);
        List<CommentVO.CommentReplyVO> vos = replyPage.getRecords().stream()
                .map(r -> toReplyVO(r, userId))
                .collect(Collectors.toList());

        return PageResult.of(vos, replyPage.getTotal(), page, size);
    }

    private void validateContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new BizException(5002, "评论内容不能为空");
        }
        if (content.length() > 500) {
            throw new BizException(5003, "评论内容不能超过500字");
        }
    }

    private CommentVO toCommentVO(Comment comment, Long userId) {
        boolean isLiked = false;
        if (userId != null) {
            LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CommentLike::getCommentId, comment.getId())
                    .eq(CommentLike::getUserId, userId);
            isLiked = commentLikeMapper.selectCount(wrapper) > 0;
        }

        return CommentVO.builder()
                .id(comment.getId())
                .novelId(comment.getNovelId())
                .userId(comment.getUserId())
                .username(comment.getUsername())
                .content(comment.getContent())
                .likes(comment.getLikes())
                .replyTo(comment.getReplyTo())
                .replyToUsername(comment.getReplyToUsername())
                .status(comment.getStatus())
                .isLiked(isLiked)
                .createTime(comment.getCreateTime())
                .build();
    }

    private CommentVO.CommentReplyVO toReplyVO(Comment comment, Long userId) {
        boolean isLiked = false;
        if (userId != null) {
            LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CommentLike::getCommentId, comment.getId())
                    .eq(CommentLike::getUserId, userId);
            isLiked = commentLikeMapper.selectCount(wrapper) > 0;
        }

        return CommentVO.CommentReplyVO.builder()
                .id(comment.getId())
                .userId(comment.getUserId())
                .username(comment.getUsername())
                .content(comment.getContent())
                .replyToUsername(comment.getReplyToUsername())
                .likes(comment.getLikes())
                .isLiked(isLiked)
                .createTime(comment.getCreateTime())
                .build();
    }
}
