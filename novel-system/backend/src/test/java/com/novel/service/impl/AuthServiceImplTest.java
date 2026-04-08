package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.dto.LoginDTO;
import com.novel.dto.RegisterDTO;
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
    private User testUser;

    @BeforeEach
    void setUp() {
        registerDTO = new RegisterDTO();
        registerDTO.setUsername("testuser");
        registerDTO.setPassword("123456");

        loginDTO = new LoginDTO();
        loginDTO.setUsername("testuser");
        loginDTO.setPassword("123456");

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("encodedPassword");
        testUser.setRole("USER");
        testUser.setRechargeBalance(BigDecimal.ZERO);
        testUser.setGiftBalance(BigDecimal.ZERO);
        testUser.setStatus(1);
    }

    @Test
    @DisplayName("用户注册 - 成功")
    void testRegisterSuccess() {
        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userMapper.insert(any(User.class))).thenReturn(1);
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
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("test-token");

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
}
