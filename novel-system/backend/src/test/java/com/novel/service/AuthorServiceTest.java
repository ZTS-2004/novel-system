package com.novel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.common.Constants;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.RoleEnum;
import com.novel.entity.AuthorApply;
import com.novel.entity.Novel;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.AuthorApplyMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.impl.AuthorServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Collections;

/**
 * 作者服务单元测试
 * 覆盖作者申请、笔名更新等核心功能
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("作者服务测试")
class AuthorServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private AuthorApplyMapper authorApplyMapper;

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AuthorServiceImpl authorService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRole(Constants.ROLE_CODE_USER);
        testUser.setPenName(null);
    }

    @Test
    @DisplayName("申请成为作者 - 成功场景")
    void applyAuthor_Success() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(authorApplyMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(authorApplyMapper.insert(any(AuthorApply.class))).thenAnswer(invocation -> {
            AuthorApply apply = invocation.getArgument(0);
            apply.setId(1L);
            return 1;
        });

        assertDoesNotThrow(() -> authorService.applyAuthor(1L, "测试笔名", "我想写小说"));
        verify(authorApplyMapper).insert(any(AuthorApply.class));
    }

    @Test
    @DisplayName("申请成为作者 - 笔名为空")
    void applyAuthor_EmptyPenName() {
        assertThrows(BizException.class, () -> authorService.applyAuthor(1L, "", "申请理由"));
    }

    @Test
    @DisplayName("申请成为作者 - 笔名过短")
    void applyAuthor_PenNameTooShort() {
        assertThrows(BizException.class, () -> authorService.applyAuthor(1L, "A", "申请理由"));
    }

    @Test
    @DisplayName("申请成为作者 - 笔名过长")
    void applyAuthor_PenNameTooLong() {
        String longPenName = "A".repeat(21);
        assertThrows(BizException.class, () -> authorService.applyAuthor(1L, longPenName, "申请理由"));
    }

    @Test
    @DisplayName("申请成为作者 - 用户不存在")
    void applyAuthor_UserNotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> authorService.applyAuthor(999L, "测试笔名", "申请理由"));
    }

    @Test
    @DisplayName("申请成为作者 - 已是作者")
    void applyAuthor_AlreadyAuthor() {
        testUser.setRole(Constants.ROLE_CODE_AUTHOR);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        assertThrows(BizException.class, () -> authorService.applyAuthor(1L, "测试笔名", "申请理由"));
    }

    @Test
    @DisplayName("申请成为作者 - 已是管理员")
    void applyAuthor_AlreadyAdmin() {
        testUser.setRole(Constants.ROLE_CODE_ADMIN);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        assertThrows(BizException.class, () -> authorService.applyAuthor(1L, "测试笔名", "申请理由"));
    }

    @Test
    @DisplayName("更新笔名 - 成功场景")
    void updatePenName_Success() {
        testUser.setRole(Constants.ROLE_CODE_AUTHOR);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(novelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> authorService.updatePenName(1L, "新笔名"));
        verify(userMapper).updateById(argThat(user -> "新笔名".equals(user.getPenName())));
    }

    @Test
    @DisplayName("更新笔名 - 笔名为空")
    void updatePenName_EmptyPenName() {
        assertThrows(BizException.class, () -> authorService.updatePenName(1L, ""));
    }

    @Test
    @DisplayName("更新笔名 - 用户不存在")
    void updatePenName_UserNotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> authorService.updatePenName(999L, "新笔名"));
    }
}
