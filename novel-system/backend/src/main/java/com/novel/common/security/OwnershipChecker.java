package com.novel.common.security;

import com.novel.entity.Chapter;
import com.novel.entity.Comment;
import com.novel.entity.Novel;
import com.novel.exception.BizException;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.CommentMapper;
import com.novel.mapper.NovelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OwnershipChecker {

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private CommentMapper commentMapper;

    public void checkNovelOwnership(Long userId, Long novelId, String action) {
        if (userId == null) {
            throw new BizException(401, "请先登录");
        }
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(404, "小说不存在");
        }
        if (!novel.getAuthorId().equals(userId)) {
            throw new BizException(403, "无权限" + action + "此小说");
        }
    }

    public void checkChapterOwnership(Long userId, Long chapterId, String action) {
        if (userId == null) {
            throw new BizException(401, "请先登录");
        }
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null) {
            throw new BizException(404, "章节不存在");
        }
        Novel novel = novelMapper.selectById(chapter.getNovelId());
        if (novel == null) {
            throw new BizException(404, "所属小说不存在");
        }
        if (!novel.getAuthorId().equals(userId)) {
            throw new BizException(403, "无权限" + action + "此章节");
        }
    }

    public void checkChapterOwnershipWithNovelId(Long userId, Long novelId, Long chapterId, String action) {
        if (userId == null) {
            throw new BizException(401, "请先登录");
        }
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(404, "小说不存在");
        }
        if (!novel.getAuthorId().equals(userId)) {
            throw new BizException(403, "无权限" + action + "此章节");
        }
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter != null && !chapter.getNovelId().equals(novelId)) {
            throw new BizException(400, "章节不属于该小说");
        }
    }

    public void checkCommentOwnership(Long userId, Long commentId, String action) {
        if (userId == null) {
            throw new BizException(401, "请先登录");
        }
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BizException(404, "评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new BizException(403, "无权限" + action + "此评论");
        }
    }

    public boolean isNovelOwner(Long userId, Long novelId) {
        if (userId == null || novelId == null) {
            return false;
        }
        Novel novel = novelMapper.selectById(novelId);
        return novel != null && novel.getAuthorId().equals(userId);
    }

    public boolean isChapterOwner(Long userId, Long chapterId) {
        if (userId == null || chapterId == null) {
            return false;
        }
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null) {
            return false;
        }
        Novel novel = novelMapper.selectById(chapter.getNovelId());
        return novel != null && novel.getAuthorId().equals(userId);
    }

    public boolean isCommentOwner(Long userId, Long commentId) {
        if (userId == null || commentId == null) {
            return false;
        }
        Comment comment = commentMapper.selectById(commentId);
        return comment != null && comment.getUserId().equals(userId);
    }
}
