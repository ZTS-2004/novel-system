package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.common.enums.RoleEnum;
import com.novel.dto.LoginDTO;
import com.novel.dto.RegisterDTO;
import com.novel.dto.UpdatePasswordDTO;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.UserMapper;
import com.novel.security.JwtUtil;
import com.novel.utils.PasswordEncoder;
import com.novel.vo.LoginVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterDTO registerDTO;
    private LoginDTO loginDTO;
    private UpdatePasswordDTO updatePasswordDTO;
    private User testUser;

    @BeforeEach
    void setUp() {
        registerDTO = new RegisterDTO();
        registerDTO.setUsername("testuser");
        registerDTO.setPassword("123456");

        loginDTO = new LoginDTO();
        loginDTO.setUsername("testuser");
        loginDTO.setPassword("123456");

        updatePasswordDTO = new UpdatePasswordDTO();
        updatePasswordDTO.setOldPassword("oldPassword123");
        updatePasswordDTO.setNewPassword("newPassword123");

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("encodedPassword");
        testUser.setRole(RoleEnum.USER.getValue());
        testUser.setRechargeBalance(BigDecimal.ZERO);
        testUser.setGiftBalance(BigDecimal.ZERO);
        testUser.setStatus(1);
    }

    @Test
    @DisplayName("用户注册 - 成功")
    void testRegisterSuccess() {
        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L); // 模拟数据库自增ID
            return 1;
        });
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("test-token");

        LoginVO result = authService.register(registerDTO);

        assertNotNull(result);
        assertEquals("test-token", result.getToken());
        assertNotNull(result.getUser());
        assertEquals("testuser", result.getUser().getUsername());
        
        verify(userMapper).insert(any(User.class));
    }

    @Test
    @DisplayName("用户注册 - 用户名已存在")
    void testRegisterUsernameExists() {
        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        BizException exception = assertThrows(BizException.class, () -> {
            authService.register(registerDTO);
        });

        assertEquals(4011, exception.getCode());
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    @DisplayName("用户注册 - 用户名为空")
    void testRegisterEmptyUsername() {
        registerDTO.setUsername("");

        BizException exception = assertThrows(BizException.class, () -> {
            authService.register(registerDTO);
        });

        assertEquals(400, exception.getCode());
    }

    @Test
    @DisplayName("用户登录 - 成功")
    void testLoginSuccess() {
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtUtil.generateToken(1L, "USER")).thenReturn("test-token");

        LoginVO result = authService.login(loginDTO);

        assertNotNull(result);
        assertEquals("test-token", result.getToken());
        assertNotNull(result.getUser());
    }

    @Test
    @DisplayName("用户登录 - 用户不存在")
    void testLoginUserNotFound() {
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            authService.login(loginDTO);
        });

        assertEquals(4012, exception.getCode());
    }

    @Test
    @DisplayName("用户登录 - 密码错误")
    void testLoginWrongPassword() {
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        BizException exception = assertThrows(BizException.class, () -> {
            authService.login(loginDTO);
        });

        assertEquals(4012, exception.getCode());
    }

    @Test
    @DisplayName("用户登录 - 账号已禁用")
    void testLoginAccountDisabled() {
        testUser.setStatus(0);
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        BizException exception = assertThrows(BizException.class, () -> {
            authService.login(loginDTO);
        });

        assertEquals(4010, exception.getCode());
    }

    // ==================== 新增测试用例 ====================

    @Test
    @DisplayName("用户注册 - 非法用户名（特殊字符）")
    void testRegisterWithInvalidUsername() {
        registerDTO.setUsername("test@user#123");

        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return 1;
        });
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("test-token");

        // 当前实现不校验特殊字符，应该能注册成功（如果业务需要可以后续添加校验）
        LoginVO result = authService.register(registerDTO);
        
        assertNotNull(result);
        assertEquals("test@user#123", result.getUser().getUsername());
    }

    @Test
    @DisplayName("用户注册 - 超长用户名")
    void testRegisterWithLongUsername() {
        StringBuilder longUsername = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            longUsername.append("a");
        }
        registerDTO.setUsername(longUsername.toString());

        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return 1;
        });
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("test-token");

        // 当前实现不限制长度，应该能注册成功
        LoginVO result = authService.register(registerDTO);
        
        assertNotNull(result);
        assertTrue(result.getUser().getUsername().length() > 50);
    }

    @Test
    @DisplayName("用户注册 - 重复用户名")
    void testRegisterWithDuplicateUsername() {
        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        BizException exception = assertThrows(BizException.class, () -> {
            authService.register(registerDTO);
        });

        assertEquals(4011, exception.getCode());
        assertEquals("用户名已存在", exception.getMessage());
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    @DisplayName("用户登录 - 错误密码")
    void testLoginWithWrongPassword() {
        loginDTO.setPassword("wrongpassword");
        
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);
        when(passwordEncoder.matches(eq("wrongpassword"), eq("encodedPassword"))).thenReturn(false);

        BizException exception = assertThrows(BizException.class, () -> {
            authService.login(loginDTO);
        });

        assertEquals(4012, exception.getCode());
        assertEquals("用户名或密码错误", exception.getMessage());
    }

    @Test
    @DisplayName("修改密码 - 旧密码错误")
    void testUpdatePasswordWithWrongOldPassword() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(passwordEncoder.matches(eq("wrongOldPassword"), eq("encodedPassword"))).thenReturn(false);

        UpdatePasswordDTO wrongOldPwdDTO = new UpdatePasswordDTO();
        wrongOldPwdDTO.setOldPassword("wrongOldPassword");
        wrongOldPwdDTO.setNewPassword("newPassword123");

        BizException exception = assertThrows(BizException.class, () -> {
            authService.updatePassword(1L, wrongOldPwdDTO);
        });

        assertEquals(400, exception.getCode());
        assertEquals("旧密码错误", exception.getMessage());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    @DisplayName("修改密码 - 成功")
    void testUpdatePasswordSuccess() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(passwordEncoder.matches(eq("oldPassword123"), eq("encodedPassword"))).thenReturn(true);
        when(passwordEncoder.encode(eq("newPassword123"))).thenReturn("newEncodedPassword");

        authService.updatePassword(1L, updatePasswordDTO);

        verify(userMapper).updateById(any(User.class));
    }

    @Test
    @DisplayName("刷新Token - 成功")
    void testRefreshToken() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(jwtUtil.generateToken(1L, "USER")).thenReturn("new-test-token");

        LoginVO result = authService.refreshToken(1L);

        assertNotNull(result);
        assertEquals("new-test-token", result.getToken());
        assertNotNull(result.getUser());
        assertEquals(1L, result.getUser().getId());
    }

    @Test
    @DisplayName("刷新Token - 用户不存在")
    void testRefreshTokenUserNotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            authService.refreshToken(999L);
        });

        assertEquals(404, exception.getCode());
        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    @DisplayName("刷新Token - 账号已禁用")
    void testRefreshTokenAccountDisabled() {
        testUser.setStatus(0);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        BizException exception = assertThrows(BizException.class, () -> {
            authService.refreshToken(1L);
        });

        assertEquals(403, exception.getCode());
        assertEquals("账号已被禁用", exception.getMessage());
    }
}
