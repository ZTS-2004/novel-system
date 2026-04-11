package com.novel.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.novel.dto.LoginDTO;
import com.novel.dto.RegisterDTO;
import com.novel.dto.UpdateProfileDTO;
import com.novel.exception.BizException;
import com.novel.exception.GlobalExceptionHandler;
import com.novel.service.AuthService;
import com.novel.vo.LoginVO;
import com.novel.vo.UserVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private String authToken;
    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_PASSWORD = "123456";
    private static final Long TEST_USER_ID = 1L;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        authToken = "test-jwt-token";
    }

    @Test
    @DisplayName("用户注册 - 成功")
    void testRegisterSuccess() throws Exception {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("newuser");
        registerDTO.setPassword("123456");

        UserVO userVO = UserVO.builder()
                .id(TEST_USER_ID)
                .username(TEST_USERNAME)
                .nickname("测试用户")
                .avatar("avatar_url")
                .balance(BigDecimal.valueOf(0))
                .build();

        LoginVO loginVO = LoginVO.builder()
                .token(authToken)
                .user(userVO)
                .build();

        when(authService.register(any(RegisterDTO.class))).thenReturn(loginVO);

        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(201))
                .andExpect(jsonPath("$.data.token").value(authToken))
                .andExpect(jsonPath("$.data.user.username").value(TEST_USERNAME));
    }

    @Test
    @DisplayName("用户注册 - 用户名已存在")
    void testRegisterUsernameExists() throws Exception {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("existinguser");
        registerDTO.setPassword("123456");

        when(authService.register(any(RegisterDTO.class)))
                .thenThrow(new BizException(com.novel.common.enums.ErrorCode.USERNAME_EXISTS));

        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(1006));
    }

    @Test
    @DisplayName("用户登录 - 成功")
    void testLoginSuccess() throws Exception {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername(TEST_USERNAME);
        loginDTO.setPassword(TEST_PASSWORD);

        UserVO userVO = UserVO.builder()
                .id(TEST_USER_ID)
                .username(TEST_USERNAME)
                .nickname("测试用户")
                .build();

        LoginVO loginVO = LoginVO.builder()
                .token(authToken)
                .user(userVO)
                .build();

        when(authService.login(any(LoginDTO.class))).thenReturn(loginVO);

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").value(authToken))
                .andExpect(jsonPath("$.data.user.username").value(TEST_USERNAME));
    }

    @Test
    @DisplayName("用户登录 - 用户名不存在")
    void testLoginUsernameNotFound() throws Exception {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("nonexistent");
        loginDTO.setPassword(TEST_PASSWORD);

        when(authService.login(any(LoginDTO.class)))
                .thenThrow(new BizException(com.novel.common.enums.ErrorCode.USER_NOT_FOUND));

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(1005));
    }

    @Test
    @DisplayName("用户登录 - 密码错误")
    void testLoginPasswordError() throws Exception {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername(TEST_USERNAME);
        loginDTO.setPassword("wrongpassword");

        when(authService.login(any(LoginDTO.class)))
                .thenThrow(new BizException(com.novel.common.enums.ErrorCode.INVALID_CREDENTIALS));

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(1001));
    }

    @Test
    @DisplayName("更新用户资料 - 用户不存在")
    void testUpdateProfileUserNotFound() throws Exception {
        UpdateProfileDTO updateProfileDTO = new UpdateProfileDTO();
        updateProfileDTO.setUsername("testuser");

        doThrow(new BizException(com.novel.common.enums.ErrorCode.USER_NOT_FOUND))
                .when(authService).updateProfile(eq(TEST_USER_ID), any(UpdateProfileDTO.class));

        mockMvc.perform(put("/users/me/profile")
                        .requestAttr("userId", TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateProfileDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(1005));
    }

    @Test
    @DisplayName("获取当前用户信息 - 成功")
    void testGetCurrentUserSuccess() throws Exception {
        UserVO userVO = UserVO.builder()
                .id(TEST_USER_ID)
                .username(TEST_USERNAME)
                .nickname("测试用户")
                .build();

        when(authService.getCurrentUser(any())).thenReturn(userVO);

        mockMvc.perform(get("/users/me")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value(TEST_USERNAME));
    }
}