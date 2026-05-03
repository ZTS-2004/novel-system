package com.novel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.Constants;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.StatusEnum;
import com.novel.dto.LoginDTO;
import com.novel.dto.RegisterDTO;
import com.novel.dto.UpdatePasswordDTO;
import com.novel.dto.UpdateProfileDTO;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.UserMapper;
import com.novel.security.JwtUtil;
import com.novel.service.impl.AuthServiceImpl;
import com.novel.service.impl.LoginSecurityServiceImpl;
import com.novel.utils.PasswordEncoder;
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
 * 认证服务单元测试
 * 覆盖注册、登录、密码修改、资料更新等核心功能
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("认证服务测试")
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private LoginSecurityServiceImpl loginSecurityService;

    @InjectMocks
    private AuthServiceImpl authService;

    private User testUser;
    private RegisterDTO registerDTO;
    private LoginDTO loginDTO;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("encodedPassword123");
        testUser.setRole(Constants.ROLE_CODE_USER);
        testUser.setRechargeBalance(BigDecimal.ZERO);
        testUser.setGiftBalance(BigDecimal.ZERO);
        testUser.setStatus(StatusEnum.NORMAL);
        testUser.setEmail("test@example.com");

        registerDTO = new RegisterDTO();
        registerDTO.setUsername("testuser");
        registerDTO.setPassword("password123");
        registerDTO.setEmail("test@example.com");

        loginDTO = new LoginDTO();
        loginDTO.setUsername("testuser");
        loginDTO.setPassword("password123");
    }

    @Test
    @DisplayName("用户注册 - 成功场景")
    void register_Success() {
        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword123");
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("test-token");
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return 1;
        });

        LoginVO result = authService.register(registerDTO);

        assertNotNull(result);
        assertEquals("test-token", result.getToken());
        assertNotNull(result.getUser());
        assertEquals("testuser", result.getUser().getUsername());
        verify(userMapper).insert(any(User.class));
        verify(jwtUtil).generateToken(anyLong(), eq(Constants.ROLE_USER));
    }

    @Test
    @DisplayName("用户注册 - 用户名为空")
    void register_EmptyUsername() {
        registerDTO.setUsername("");

        assertThrows(BizException.class, () -> authService.register(registerDTO));
        verify(userMapper, never()).insert(any());
    }

    @Test
    @DisplayName("用户注册 - 密码为空")
    void register_EmptyPassword() {
        registerDTO.setPassword("");

        assertThrows(BizException.class, () -> authService.register(registerDTO));
        verify(userMapper, never()).insert(any());
    }

    @Test
    @DisplayName("用户注册 - 用户名已存在")
    void register_UsernameExists() {
        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        BizException exception = assertThrows(BizException.class, () -> authService.register(registerDTO));
        assertEquals(ErrorCode.USERNAME_EXISTS.getCode(), exception.getCode());
        verify(userMapper, never()).insert(any());
    }

    @Test
    @DisplayName("用户注册 - 邮箱格式不正确")
    void register_InvalidEmail() {
        registerDTO.setEmail("invalid-email");

        assertThrows(BizException.class, () -> authService.register(registerDTO));
        verify(userMapper, never()).insert(any());
    }

    @Test
    @DisplayName("用户注册 - 邮箱已被使用")
    void register_EmailAlreadyUsed() {
        when(userMapper.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(0L)
                .thenReturn(1L);

        assertThrows(BizException.class, () -> authService.register(registerDTO));
        verify(userMapper, never()).insert(any());
    }

    @Test
    @DisplayName("用户登录 - 成功场景")
    void login_Success() {
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);
        when(passwordEncoder.matches("password123", "encodedPassword123")).thenReturn(true);
        when(loginSecurityService.isAccountLocked("testuser")).thenReturn(false);
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("test-token");

        LoginVO result = authService.login(loginDTO);

        assertNotNull(result);
        assertEquals("test-token", result.getToken());
        assertEquals("testuser", result.getUser().getUsername());
        verify(loginSecurityService).clearLoginFailure("testuser");
    }

    @Test
    @DisplayName("用户登录 - 账号被锁定")
    void login_AccountLocked() {
        when(loginSecurityService.isAccountLocked("testuser")).thenReturn(true);
        when(loginSecurityService.getRemainingLockTime("testuser")).thenReturn(5L);

        BizException exception = assertThrows(BizException.class, () -> authService.login(loginDTO));
        assertEquals(ErrorCode.ACCOUNT_LOCKED.getCode(), exception.getCode());
        verify(userMapper, never()).selectOne(any());
    }

    @Test
    @DisplayName("用户登录 - 用户不存在")
    void login_UserNotFound() {
        when(loginSecurityService.isAccountLocked("testuser")).thenReturn(false);
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> authService.login(loginDTO));
        assertEquals(ErrorCode.INVALID_CREDENTIALS.getCode(), exception.getCode());
        verify(loginSecurityService).recordLoginFailure("testuser");
    }

    @Test
    @DisplayName("用户登录 - 密码错误")
    void login_WrongPassword() {
        when(loginSecurityService.isAccountLocked("testuser")).thenReturn(false);
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);
        when(passwordEncoder.matches("password123", "encodedPassword123")).thenReturn(false);

        BizException exception = assertThrows(BizException.class, () -> authService.login(loginDTO));
        assertEquals(ErrorCode.INVALID_CREDENTIALS.getCode(), exception.getCode());
        verify(loginSecurityService).recordLoginFailure("testuser");
    }

    @Test
    @DisplayName("用户登录 - 账号已禁用")
    void login_UserDisabled() {
        testUser.setStatus(StatusEnum.DISABLED);
        when(loginSecurityService.isAccountLocked("testuser")).thenReturn(false);
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);
        when(passwordEncoder.matches("password123", "encodedPassword123")).thenReturn(true);

        BizException exception = assertThrows(BizException.class, () -> authService.login(loginDTO));
        assertEquals(ErrorCode.USER_DISABLED.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("获取当前用户信息 - 成功")
    void getCurrentUser_Success() {
        when(userMapper.selectById(1L)).thenReturn(testUser);

        UserVO result = authService.getCurrentUser(1L);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals(Constants.ROLE_USER, result.getRole());
    }

    @Test
    @DisplayName("获取当前用户信息 - 用户不存在")
    void getCurrentUser_UserNotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> authService.getCurrentUser(999L));
    }

    @Test
    @DisplayName("修改密码 - 成功")
    void updatePassword_Success() {
        UpdatePasswordDTO dto = new UpdatePasswordDTO();
        dto.setOldPassword("oldPassword");
        dto.setNewPassword("newPassword");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(passwordEncoder.matches("oldPassword", "encodedPassword123")).thenReturn(true);
        when(passwordEncoder.encode("newPassword")).thenReturn("newEncodedPassword");

        assertDoesNotThrow(() -> authService.updatePassword(1L, dto));
        verify(userMapper).updateById(testUser);
        assertEquals("newEncodedPassword", testUser.getPassword());
    }

    @Test
    @DisplayName("修改密码 - 旧密码错误")
    void updatePassword_WrongOldPassword() {
        UpdatePasswordDTO dto = new UpdatePasswordDTO();
        dto.setOldPassword("wrongPassword");
        dto.setNewPassword("newPassword");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(passwordEncoder.matches("wrongPassword", "encodedPassword123")).thenReturn(false);

        assertThrows(BizException.class, () -> authService.updatePassword(1L, dto));
        verify(userMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("修改密码 - 用户不存在")
    void updatePassword_UserNotFound() {
        UpdatePasswordDTO dto = new UpdatePasswordDTO();
        dto.setOldPassword("oldPassword");
        dto.setNewPassword("newPassword");

        when(userMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> authService.updatePassword(999L, dto));
    }

    @Test
    @DisplayName("更新用户资料 - 成功")
    void updateProfile_Success() {
        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setUsername("newUsername");
        dto.setGender(1);
        dto.setEmail("new@example.com");
        dto.setAvatar("new-avatar.jpg");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        assertDoesNotThrow(() -> authService.updateProfile(1L, dto));
        verify(userMapper).updateById(testUser);
        assertEquals("newUsername", testUser.getUsername());
        assertEquals(1, testUser.getGender());
        assertEquals("new@example.com", testUser.getEmail());
        assertEquals("new-avatar.jpg", testUser.getAvatar());
    }

    @Test
    @DisplayName("更新用户资料 - 用户名已存在")
    void updateProfile_UsernameExists() {
        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setUsername("existingUser");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        assertThrows(BizException.class, () -> authService.updateProfile(1L, dto));
        verify(userMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("刷新Token - 成功")
    void refreshToken_Success() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("new-token");

        LoginVO result = authService.refreshToken(1L);

        assertNotNull(result);
        assertEquals("new-token", result.getToken());
    }

    @Test
    @DisplayName("刷新Token - 用户已禁用")
    void refreshToken_UserDisabled() {
        testUser.setStatus(StatusEnum.DISABLED);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        assertThrows(BizException.class, () -> authService.refreshToken(1L));
    }
}
