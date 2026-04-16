package com.novel.service.impl;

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
import com.novel.service.CommentService;
import com.novel.service.NotificationService;
import com.novel.utils.HtmlUtils;
import com.novel.vo.CommentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private CommentLikeMapper commentLikeMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    @Transactional
    public void addComment(Long userId, Long novelId, String content, Long parentId) {
        log.info("[评论] 用户发表评论 - userId={}, novelId={}, parentId={}, contentLength={}", userId, novelId, parentId, content != null ? content.length() : 0);

        if (userId == null) {
            log.error("[评论] 用户未登录 - novelId={}", novelId);
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        if (content == null || content.trim().isEmpty()) {
            log.warn("[评论] 评论内容为空 - userId={}, novelId={}", userId, novelId);
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }
        if (content.length() > 1000) {
            log.warn("[评论] 评论内容过长 - userId={}, novelId={}, length={}", userId, novelId, content.length());
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }

        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            log.error("[评论] 小说不存在 - novelId={}, userId={}", novelId, userId);
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }

        if (parentId != null) {
            Comment parent = commentMapper.selectById(parentId);
            if (parent == null || !parent.getNovelId().equals(novelId)) {
                log.warn("[评论] 回复的评论不存在或不属于该小说 - parentId={}, novelId={}", parentId, novelId);
                throw new BizException(ErrorCode.COMMENT_NOT_FOUND);
            }
        }

        Comment comment = new Comment();
        comment.setNovelId(novelId);
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setContent(HtmlUtils.escapeHtml(content));
        comment.setLikeCount(0);
        comment.setStatus(1);
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);
        log.info("[评论] 评论发布成功 - commentId={}, userId={}, novelId={}", comment.getId(), userId, novelId);

        User user = userMapper.selectById(userId);
        String userName = user != null ? (user.getPenName() != null ? user.getPenName() : user.getUsername()) : "某用户";

        if (parentId != null) {
            Comment parent = commentMapper.selectById(parentId);
            if (parent != null && !parent.getUserId().equals(userId)) {
                notificationService.sendNotification(
                    parent.getUserId(),
                    "COMMENT_REPLY",
                    "收到回复通知",
                    "用户 " + userName + " 回复了您的评论: " + content.substring(0, Math.min(50, content.length())),
                    novelId,
                    "NOVEL"
                );
                log.debug("[评论] 发送回复通知 - parentUserId={}, commentId={}", parent.getUserId(), comment.getId());
            }
        } else {
            if (novel.getAuthorId() != null && !novel.getAuthorId().equals(userId)) {
                notificationService.sendNotification(
                    novel.getAuthorId(),
                    "COMMENT",
                    "收到新评论",
                    "用户 " + userName + " 评论了您的作品《" + novel.getTitle() + "》: " + content.substring(0, Math.min(50, content.length())),
                    novelId,
                    "NOVEL"
                );
                log.debug("[评论] 发送新评论通知 - authorId={}, commentId={}", novel.getAuthorId(), comment.getId());
            }
        }
        log.info("[评论] 评论流程完成 - commentId={}", comment.getId());
    }

    @Override
    @Transactional
    public void deleteComment(Long userId, Long commentId) {
        log.info("[评论删除] 删除评论请求 - userId={}, commentId={}", userId, commentId);

        if (userId == null) {
            log.error("[评论删除] 用户未登录 - commentId={}", commentId);
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            log.error("[评论删除] 评论不存在 - commentId={}", commentId);
            throw new BizException(ErrorCode.COMMENT_NOT_FOUND);
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            log.error("[评论删除] 用户不存在 - userId={}", userId);
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        boolean isOwner = comment.getUserId().equals(userId);
        boolean isAdmin = user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();
        Novel commentNovel = novelMapper.selectById(comment.getNovelId());
        boolean isAuthor = commentNovel != null && userId.equals(commentNovel.getAuthorId());
        log.debug("[评论删除] 权限检查 - commentId={}, userId={}, isOwner={}, isAdmin={}, isAuthor={}", commentId, userId, isOwner, isAdmin, isAuthor);

        if (!isOwner && !isAdmin && !isAuthor) {
            log.warn("[评论删除] 无删除权限 - commentId={}, userId={}", commentId, userId);
            throw new BizException(ErrorCode.COMMENT_CANNOT_DELETE);
        }

        softDeleteWithReplies(commentId);
        log.info("[评论删除] 评论删除成功 - commentId={}, userId={}", commentId, userId);
    }

    private void softDeleteWithReplies(Long commentId) {
        LambdaQueryWrapper<Comment> replyWrapper = new LambdaQueryWrapper<>();
        replyWrapper.eq(Comment::getParentId, commentId);
        List<Comment> replies = commentMapper.selectList(replyWrapper);

        for (Comment reply : replies) {
            softDeleteWithReplies(reply.getId());
        }

        Comment comment = commentMapper.selectById(commentId);
        if (comment != null && comment.getStatus() != 0) {
            comment.setStatus(0);
            commentMapper.updateById(comment);
        }
    }

    @Override
    @Transactional
    public void updateComment(Long userId, Long commentId, String content) {
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        if (content == null || content.trim().isEmpty()) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }
        if (content.length() > 1000) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BizException(ErrorCode.COMMENT_NOT_FOUND);
        }

        User user = userMapper.selectById(userId);
        boolean isOwner = comment.getUserId().equals(userId);
        boolean isAdmin = user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole();

        if (!isOwner && !isAdmin) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }

        comment.setContent(HtmlUtils.escapeHtml(content));
        comment.setUpdateTime(LocalDateTime.now());
        commentMapper.updateById(comment);
    }

    @Override
    @Transactional
    public void likeComment(Long userId, Long commentId) {
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getStatus() == 0) {
            throw new BizException(ErrorCode.COMMENT_NOT_FOUND);
        }

        LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommentLike::getCommentId, commentId)
               .eq(CommentLike::getUserId, userId);

        if (commentLikeMapper.selectCount(wrapper) > 0) {
            throw new BizException(ErrorCode.COMMENT_ALREADY_LIKED);
        }

        CommentLike like = new CommentLike();
        like.setCommentId(commentId);
        like.setUserId(userId);
        like.setCreateTime(LocalDateTime.now());
        commentLikeMapper.insert(like);

        comment.setLikeCount(comment.getLikeCount() == null ? 1 : comment.getLikeCount() + 1);
        commentMapper.updateById(comment);

        if (!comment.getUserId().equals(userId)) {
            User liker = userMapper.selectById(userId);
            User commentOwner = userMapper.selectById(comment.getUserId());
            String likerName = liker != null ? (liker.getPenName() != null ? liker.getPenName() : liker.getUsername()) : "某用户";
            String ownerName = commentOwner != null ? (commentOwner.getPenName() != null ? commentOwner.getPenName() : commentOwner.getUsername()) : "用户";

            Novel novel = novelMapper.selectById(comment.getNovelId());
            String novelTitle = novel != null ? novel.getTitle() : "作品";

            notificationService.sendNotification(
                comment.getUserId(),
                "COMMENT_LIKE",
                "收到点赞通知",
                "用户 " + likerName + " 点赞了您在《" + novelTitle + "》下的评论",
                comment.getNovelId(),
                "NOVEL"
            );
        }
    }

    @Override
    @Transactional
    public void unlikeComment(Long userId, Long commentId) {
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }

        LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommentLike::getCommentId, commentId)
               .eq(CommentLike::getUserId, userId);

        CommentLike like = commentLikeMapper.selectOne(wrapper);
        if (like == null) {
            throw new BizException(ErrorCode.COMMENT_NOT_LIKED);
        }

        commentLikeMapper.deleteById(like.getId());

        Comment comment = commentMapper.selectById(commentId);
        if (comment != null) {
            comment.setLikeCount(Math.max(0, (comment.getLikeCount() == null ? 0 : comment.getLikeCount()) - 1));
            commentMapper.updateById(comment);
        }
    }

    @Override
    public PageResult<CommentVO> getComments(Long novelId, Integer page, Integer size, String sort, Long userId) {
        page = page == null ? 1 : page;
        size = size == null ? 20 : size;
        sort = (sort == null || (!"asc".equals(sort) && !"desc".equals(sort))) ? "desc" : sort;

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getNovelId, novelId)
               .eq(Comment::getStatus, 1)
               .isNull(Comment::getParentId);

        if ("asc".equals(sort)) {
            wrapper.orderByAsc(Comment::getCreateTime);
        } else {
            wrapper.orderByDesc(Comment::getCreateTime);
        }

        Page<Comment> commentPage = commentMapper.selectPage(new Page<>(page, size), wrapper);

        List<Comment> parentComments = commentPage.getRecords();
        if (parentComments.isEmpty()) {
            return new PageResult<>(new ArrayList<>(), 0L, page, size);
        }

        List<Long> parentIds = parentComments.stream().map(Comment::getId).collect(Collectors.toList());

        LambdaQueryWrapper<Comment> replyWrapper = new LambdaQueryWrapper<>();
        replyWrapper.eq(Comment::getNovelId, novelId)
                    .eq(Comment::getStatus, 1)
                    .in(Comment::getParentId, parentIds)
                    .orderByDesc(Comment::getCreateTime);
        List<Comment> allReplies = commentMapper.selectList(replyWrapper);

        Map<Long, List<Comment>> repliesMap = allReplies.stream()
                .collect(Collectors.groupingBy(Comment::getParentId));

        Set<Long> likedCommentIds;
        if (userId != null) {
            LambdaQueryWrapper<CommentLike> likeWrapper = new LambdaQueryWrapper<>();
            likeWrapper.eq(CommentLike::getUserId, userId)
                       .in(CommentLike::getCommentId, parentIds);
            List<CommentLike> likes = commentLikeMapper.selectList(likeWrapper);
            likedCommentIds = likes.stream().map(CommentLike::getCommentId).collect(Collectors.toSet());
        } else {
            likedCommentIds = new HashSet<>();
        }

        Set<Long> allUserIds = new HashSet<>();
        parentComments.forEach(c -> allUserIds.add(c.getUserId()));
        allReplies.forEach(r -> allUserIds.add(r.getUserId()));
        Map<Long, User> userMap = new HashMap<>();
        if (!allUserIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(allUserIds);
            users.forEach(u -> userMap.put(u.getId(), u));
        }

        Map<Long, List<Comment>> finalRepliesMap = repliesMap;
        List<CommentVO> voList = parentComments.stream().map(comment -> {
            User user = userMap.get(comment.getUserId());
            List<CommentVO> replies = new ArrayList<>();
            List<Comment> commentReplies = finalRepliesMap.get(comment.getId());
            if (commentReplies != null) {
                replies = commentReplies.stream().map(reply -> {
                    User replyUser = userMap.get(reply.getUserId());
                    return convertToVO(reply, replyUser, false);
                }).collect(Collectors.toList());
            }

            return CommentVO.builder()
                    .id(comment.getId())
                    .novelId(comment.getNovelId())
                    .userId(comment.getUserId())
                    .username(user != null ? user.getUsername() : "")
                    .avatar(user != null ? user.getAvatar() : "")
                    .penName(user != null ? user.getPenName() : "")
                    .parentId(comment.getParentId())
                    .content(comment.getContent())
                    .likeCount(comment.getLikeCount() != null ? comment.getLikeCount() : 0)
                    .isLiked(likedCommentIds.contains(comment.getId()))
                    .createTime(comment.getCreateTime())
                    .replies(replies)
                    .replyCount(replies.size())
                    .build();
        }).collect(Collectors.toList());

        return new PageResult<>(voList, commentPage.getTotal(), page, size);
    }

    @Override
    public CommentVO getCommentById(Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getStatus() == 0) {
            return null;
        }
        User user = userMapper.selectById(comment.getUserId());
        return convertToVO(comment, user, false);
    }

    @Override
    public List<CommentVO> getRepliesByParentId(Long parentId, Integer page, Integer size) {
        page = page == null ? 1 : page;
        size = size == null ? 20 : size;

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getParentId, parentId)
               .eq(Comment::getStatus, 1)
               .orderByAsc(Comment::getCreateTime);

        Page<Comment> replyPage = commentMapper.selectPage(new Page<>(page, size), wrapper);
        List<Comment> replies = replyPage.getRecords();

        if (replies.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> userIds = replies.stream().map(Comment::getUserId).collect(Collectors.toSet());
        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            userMapper.selectBatchIds(userIds).forEach(u -> userMap.put(u.getId(), u));
        }

        return replies.stream().map(reply -> {
            User user = userMap.get(reply.getUserId());
            return convertToVO(reply, user, false);
        }).collect(Collectors.toList());
    }

    private CommentVO convertToVO(Comment comment, User user, boolean isLiked) {
        return CommentVO.builder()
                .id(comment.getId())
                .novelId(comment.getNovelId())
                .userId(comment.getUserId())
                .username(user != null ? user.getUsername() : "")
                .avatar(user != null ? user.getAvatar() : "")
                .penName(user != null ? user.getPenName() : "")
                .parentId(comment.getParentId())
                .content(comment.getContent())
                .likeCount(comment.getLikeCount() != null ? comment.getLikeCount() : 0)
                .isLiked(isLiked)
                .createTime(comment.getCreateTime())
                .build();
    }
}
