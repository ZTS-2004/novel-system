package com.novel.controller;

import com.novel.common.Result;
import com.novel.dto.LoginDTO;
import com.novel.dto.RegisterDTO;
import com.novel.dto.UpdatePasswordDTO;
import com.novel.dto.UpdateProfileDTO;
import com.novel.security.JwtInterceptor;
import com.novel.service.AuthService;
import com.novel.service.AuthorService;
import com.novel.vo.LoginVO;
import com.novel.vo.UserVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 认证控制器单元测试
 * 覆盖注册、登录、登出、资料修改等接口
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("认证控制器测试")
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private AuthorService authorService;

    @Mock
    private JwtInterceptor jwtInterceptor;

    @InjectMocks
    private AuthController authController;

    private LoginVO testLoginVO;
    private UserVO testUserVO;

    @BeforeEach
    void setUp() {
        testUserVO = UserVO.builder()
                .id(1L)
                .username("testuser")
                .role("USER")
                .balance(BigDecimal.ZERO)
                .rechargeBalance(BigDecimal.ZERO)
                .giftBalance(BigDecimal.ZERO)
                .status(1)
                .build();

        testLoginVO = LoginVO.builder()
                .token("test-token")
                .user(testUserVO)
                .build();
    }

    @Test
    @DisplayName("用户注册 - 成功")
    void register_Success() {
        RegisterDTO dto = new RegisterDTO();
        dto.setUsername("testuser");
        dto.setPassword("password123");

        when(authService.register(any(RegisterDTO.class))).thenReturn(testLoginVO);

        Result<LoginVO> result = authController.register(dto);

        assertNotNull(result);
        assertEquals(201, result.getCode());
        assertEquals("test-token", result.getData().getToken());
        verify(authService).register(any(RegisterDTO.class));
    }

    @Test
    @DisplayName("用户登录 - 成功")
    void login_Success() {
        LoginDTO dto = new LoginDTO();
        dto.setUsername("testuser");
        dto.setPassword("password123");

        when(authService.login(any(LoginDTO.class))).thenReturn(testLoginVO);

        Result<LoginVO> result = authController.login(dto);

        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("test-token", result.getData().getToken());
    }

    @Test
    @DisplayName("用户登出 - 成功")
    void logout_Success() {
        doNothing().when(jwtInterceptor).blacklistToken(anyString());

        Result<Void> result = authController.logout(1L, "test-token");

        assertNotNull(result);
        assertEquals(204, result.getCode());
        verify(jwtInterceptor).blacklistToken("test-token");
    }

    @Test
    @DisplayName("获取当前用户信息 - 成功")
    void getCurrentUser_Success() {
        when(authService.getCurrentUser(1L)).thenReturn(testUserVO);

        Result<UserVO> result = authController.getCurrentUser(1L);

        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("testuser", result.getData().getUsername());
    }

    @Test
    @DisplayName("修改密码 - 成功")
    void updatePassword_Success() {
        UpdatePasswordDTO dto = new UpdatePasswordDTO();
        dto.setOldPassword("oldPassword");
        dto.setNewPassword("newPassword");

        doNothing().when(authService).updatePassword(anyLong(), any(UpdatePasswordDTO.class));

        Result<Void> result = authController.updatePassword(1L, dto);

        assertNotNull(result);
        assertEquals(204, result.getCode());
        verify(authService).updatePassword(eq(1L), any(UpdatePasswordDTO.class));
    }

    @Test
    @DisplayName("更新用户资料 - 成功")
    void updateProfile_Success() {
        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setUsername("newUsername");
        dto.setGender(1);

        doNothing().when(authService).updateProfile(anyLong(), any(UpdateProfileDTO.class));

        Result<Void> result = authController.updateProfile(1L, dto);

        assertNotNull(result);
        assertEquals(204, result.getCode());
        verify(authService).updateProfile(eq(1L), any(UpdateProfileDTO.class));
    }

    @Test
    @DisplayName("更新笔名 - 成功")
    void updatePenName_Success() {
        doNothing().when(authorService).updatePenName(anyLong(), anyString());

        java.util.Map<String, String> request = new java.util.HashMap<>();
        request.put("penName", "测试笔名");

        Result<Void> result = authController.updatePenName(1L, request);

        assertNotNull(result);
        assertEquals(204, result.getCode());
        verify(authorService).updatePenName(1L, "测试笔名");
    }

    @Test
    @DisplayName("更新笔名 - 笔名为空")
    void updatePenName_EmptyPenName() {
        java.util.Map<String, String> request = new java.util.HashMap<>();
        request.put("penName", "");

        Result<Void> result = authController.updatePenName(1L, request);

        assertNotNull(result);
        assertEquals(400, result.getCode());
        verify(authorService, never()).updatePenName(anyLong(), anyString());
    }

    @Test
    @DisplayName("更新笔名 - 笔名为null")
    void updatePenName_NullPenName() {
        java.util.Map<String, String> request = new java.util.HashMap<>();

        Result<Void> result = authController.updatePenName(1L, request);

        assertNotNull(result);
        assertEquals(400, result.getCode());
    }

    @Test
    @DisplayName("刷新Token - 成功")
    void refreshToken_Success() {
        when(authService.refreshToken(anyLong())).thenReturn(testLoginVO);
        doNothing().when(jwtInterceptor).blacklistToken(anyString());

        Result<LoginVO> result = authController.refreshToken(1L, "old-token");

        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(jwtInterceptor).blacklistToken("old-token");
        verify(authService).refreshToken(1L);
    }
}
