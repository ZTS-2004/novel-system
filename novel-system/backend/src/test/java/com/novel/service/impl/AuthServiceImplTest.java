package com.novel.service.impl;

import com.novel.common.Constants;
import com.novel.common.enums.StatusEnum;
import com.novel.dto.LoginDTO;
import com.novel.dto.RegisterDTO;
import com.novel.dto.UpdatePasswordDTO;
import com.novel.dto.UpdateProfileDTO;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.UserMapper;
import com.novel.security.JwtUtil;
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
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    private User testUser;
    private static final Long TEST_USER_ID = 1L;
    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_PASSWORD = "123456";
    private static final String ENCODED_PASSWORD = "encoded_password_hash";

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(TEST_USER_ID);
        testUser.setUsername(TEST_USERNAME);
        testUser.setPassword(ENCODED_PASSWORD);
        testUser.setRole(Constants.ROLE_CODE_USER);
        testUser.setRechargeBalance(BigDecimal.valueOf(100));
        testUser.setGiftBalance(BigDecimal.valueOf(50));
        testUser.setStatus(StatusEnum.NORMAL);
        testUser.setGender(1);
        testUser.setEmail("test@example.com");
        testUser.setAvatar("avatar_url");
    }

    @Test
    @DisplayName("用户注册 - 成功")
    void testRegisterSuccess() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("newuser");
        registerDTO.setPassword("123456");

        when(userMapper.selectCount(any())).thenReturn(0L);
        when(passwordEncoder.encode("123456")).thenReturn(ENCODED_PASSWORD);
        doAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(TEST_USER_ID);
            return null;
        }).when(userMapper).insert(any(User.class));
        doReturn("test-jwt-token").when(jwtUtil).generateToken(anyLong(), anyString());

        LoginVO result = authService.register(registerDTO);

        assertNotNull(result);
        assertEquals("test-jwt-token", result.getToken());
        assertNotNull(result.getUser());
        assertEquals("newuser", result.getUser().getUsername());
        verify(userMapper).insert(any(User.class));
    }

    @Test
    @DisplayName("用户注册 - 用户名为空")
    void testRegisterWithEmptyUsername() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("");
        registerDTO.setPassword("123456");

        BizException exception = assertThrows(BizException.class, () -> authService.register(registerDTO));
        assertEquals(400, exception.getCode());
        assertTrue(exception.getMessage().contains("用户名不能为空"));
    }

    @Test
    @DisplayName("用户注册 - 密码为空")
    void testRegisterWithEmptyPassword() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("newuser");
        registerDTO.setPassword("");

        BizException exception = assertThrows(BizException.class, () -> authService.register(registerDTO));
        assertEquals(400, exception.getCode());
        assertTrue(exception.getMessage().contains("密码不能为空"));
    }

    @Test
    @DisplayName("用户注册 - 用户名已存在")
    void testRegisterUsernameExists() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername(TEST_USERNAME);
        registerDTO.setPassword("123456");

        when(userMapper.selectCount(any())).thenReturn(1L);

        BizException exception = assertThrows(BizException.class, () -> authService.register(registerDTO));
        assertEquals(4011, exception.getCode());
        assertTrue(exception.getMessage().contains("用户名已存在"));
    }

    @Test
    @DisplayName("用户登录 - 成功")
    void testLoginSuccess() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername(TEST_USERNAME);
        loginDTO.setPassword(TEST_PASSWORD);

        when(userMapper.selectOne(any())).thenReturn(testUser);
        when(passwordEncoder.matches(TEST_PASSWORD, ENCODED_PASSWORD)).thenReturn(true);
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("test-jwt-token");

        LoginVO result = authService.login(loginDTO);

        assertNotNull(result);
        assertEquals("test-jwt-token", result.getToken());
        assertNotNull(result.getUser());
        assertEquals(TEST_USERNAME, result.getUser().getUsername());
    }

    @Test
    @DisplayName("用户登录 - 用户不存在")
    void testLoginUserNotFound() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("nonexistent");
        loginDTO.setPassword(TEST_PASSWORD);

        when(userMapper.selectOne(any())).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> authService.login(loginDTO));
        assertEquals(4012, exception.getCode());
    }

    @Test
    @DisplayName("用户登录 - 密码错误")
    void testLoginWrongPassword() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername(TEST_USERNAME);
        loginDTO.setPassword("wrongpassword");

        when(userMapper.selectOne(any())).thenReturn(testUser);
        when(passwordEncoder.matches("wrongpassword", ENCODED_PASSWORD)).thenReturn(false);

        BizException exception = assertThrows(BizException.class, () -> authService.login(loginDTO));
        assertEquals(4012, exception.getCode());
    }

    @Test
    @DisplayName("用户登录 - 账号已禁用")
    void testLoginAccountDisabled() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername(TEST_USERNAME);
        loginDTO.setPassword(TEST_PASSWORD);

        testUser.setStatus(StatusEnum.DISABLED);
        when(userMapper.selectOne(any())).thenReturn(testUser);
        when(passwordEncoder.matches(TEST_PASSWORD, ENCODED_PASSWORD)).thenReturn(true);

        BizException exception = assertThrows(BizException.class, () -> authService.login(loginDTO));
        assertEquals(4010, exception.getCode());
        assertTrue(exception.getMessage().contains("账号已禁用"));
    }

    @Test
    @DisplayName("获取当前用户信息 - 成功")
    void testGetCurrentUserSuccess() {
        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);

        UserVO result = authService.getCurrentUser(TEST_USER_ID);

        assertNotNull(result);
        assertEquals(TEST_USER_ID, result.getId());
        assertEquals(TEST_USERNAME, result.getUsername());
        assertEquals(BigDecimal.valueOf(150), result.getBalance());
    }

    @Test
    @DisplayName("获取当前用户信息 - 用户不存在")
    void testGetCurrentUserNotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> authService.getCurrentUser(999L));
        assertEquals(404, exception.getCode());
    }

    @Test
    @DisplayName("修改密码 - 成功")
    void testUpdatePasswordSuccess() {
        UpdatePasswordDTO dto = new UpdatePasswordDTO();
        dto.setOldPassword(TEST_PASSWORD);
        dto.setNewPassword("newpassword123");

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(passwordEncoder.matches(TEST_PASSWORD, ENCODED_PASSWORD)).thenReturn(true);
        when(passwordEncoder.encode("newpassword123")).thenReturn("new_encoded_password");

        authService.updatePassword(TEST_USER_ID, dto);

        verify(userMapper).updateById(any(User.class));
    }

    @Test
    @DisplayName("修改密码 - 旧密码错误")
    void testUpdatePasswordWrongOldPassword() {
        UpdatePasswordDTO dto = new UpdatePasswordDTO();
        dto.setOldPassword("wrongoldpassword");
        dto.setNewPassword("newpassword123");

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(passwordEncoder.matches("wrongoldpassword", ENCODED_PASSWORD)).thenReturn(false);

        BizException exception = assertThrows(BizException.class, () -> authService.updatePassword(TEST_USER_ID, dto));
        assertEquals(400, exception.getCode());
    }

    @Test
    @DisplayName("修改密码 - 用户不存在")
    void testUpdatePasswordUserNotFound() {
        UpdatePasswordDTO dto = new UpdatePasswordDTO();
        dto.setOldPassword(TEST_PASSWORD);
        dto.setNewPassword("newpassword123");

        when(userMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> authService.updatePassword(999L, dto));
        assertEquals(404, exception.getCode());
    }

    @Test
    @DisplayName("更新个人资料 - 成功")
    void testUpdateProfileSuccess() {
        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setUsername("newusername");
        dto.setGender(0);
        dto.setEmail("newemail@test.com");
        dto.setAvatar("new_avatar.jpg");

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(userMapper.selectCount(any())).thenReturn(0L);

        authService.updateProfile(TEST_USER_ID, dto);

        verify(userMapper).updateById(any(User.class));
    }

    @Test
    @DisplayName("更新个人资料 - 用户名已被占用")
    void testUpdateProfileUsernameTaken() {
        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setUsername("otheruser");

        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(userMapper.selectCount(any())).thenReturn(1L);

        BizException exception = assertThrows(BizException.class, () -> authService.updateProfile(TEST_USER_ID, dto));
        assertEquals(4011, exception.getCode());
    }

    @Test
    @DisplayName("刷新Token - 成功")
    void testRefreshTokenSuccess() {
        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("new-test-jwt-token");

        LoginVO result = authService.refreshToken(TEST_USER_ID);

        assertNotNull(result);
        assertEquals("new-test-jwt-token", result.getToken());
    }

    @Test
    @DisplayName("刷新Token - 用户不存在")
    void testRefreshTokenUserNotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> authService.refreshToken(999L));
        assertEquals(404, exception.getCode());
    }

    @Test
    @DisplayName("刷新Token - 账号被禁用")
    void testRefreshTokenAccountDisabled() {
        testUser.setStatus(0);
        when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);

        BizException exception = assertThrows(BizException.class, () -> authService.refreshToken(TEST_USER_ID));
        assertEquals(403, exception.getCode());
    }
}
