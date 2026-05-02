package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.common.Constants;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.RoleEnum;
import com.novel.common.enums.StatusEnum;
import com.novel.dto.LoginDTO;
import com.novel.dto.RegisterDTO;
import com.novel.dto.UpdatePasswordDTO;
import com.novel.dto.UpdateProfileDTO;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.UserMapper;
import com.novel.security.JwtUtil;
import com.novel.service.AuthService;
import com.novel.utils.PasswordEncoder;
import com.novel.vo.LoginVO;
import com.novel.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private LoginSecurityServiceImpl loginSecurityService;

    @Override
    public LoginVO register(RegisterDTO dto) {
        log.info("[注册] 用户注册请求 - username={}", dto.getUsername());
        
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty()) {
            log.warn("[注册] 用户名不能为空 - username={}", dto.getUsername());
            throw new BizException(ErrorCode.BAD_REQUEST);
        }
        
        if (dto.getPassword() == null || dto.getPassword().trim().isEmpty()) {
            log.warn("[注册] 密码不能为空 - username={}", dto.getUsername());
            throw new BizException(ErrorCode.BAD_REQUEST);
        }
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            log.warn("[注册] 用户名已存在 - username={}", dto.getUsername());
            throw new BizException(ErrorCode.USERNAME_EXISTS);
        }

        // 邮箱格式验证和唯一性检查
        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {
            String email = dto.getEmail().trim();
            // 验证邮箱格式
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                log.warn("[注册] 邮箱格式不正确 - username={}, email={}", dto.getUsername(), email);
                throw new BizException(ErrorCode.BAD_REQUEST, "邮箱格式不正确");
            }
            // 检查邮箱唯一性
            LambdaQueryWrapper<User> emailWrapper = new LambdaQueryWrapper<>();
            emailWrapper.eq(User::getEmail, email);
            if (userMapper.selectCount(emailWrapper) > 0) {
                log.warn("[注册] 邮箱已被使用 - username={}, email={}", dto.getUsername(), email);
                throw new BizException(ErrorCode.BAD_REQUEST, "该邮箱已被注册");
            }
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(Constants.ROLE_CODE_USER);
        user.setRechargeBalance(BigDecimal.ZERO);
        user.setGiftBalance(BigDecimal.ZERO);
        user.setStatus(StatusEnum.NORMAL);
        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {
            user.setEmail(dto.getEmail().trim());
        }
        userMapper.insert(user);
        
        log.info("[注册] 用户注册成功 - userId={}, username={}", user.getId(), user.getUsername());

        String token = jwtUtil.generateToken(user.getId(), Constants.ROLE_USER);
        log.debug("[注册] 生成Token成功 - userId={}", user.getId());
        return LoginVO.builder()
                .token(token)
                .user(toUserVO(user))
                .build();
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        log.info("[登录] 用户登录请求 - username={}", dto.getUsername());
        
        // 检查账号是否被锁定
        if (loginSecurityService.isAccountLocked(dto.getUsername())) {
            long remainingTime = loginSecurityService.getRemainingLockTime(dto.getUsername());
            log.warn("[登录] 账号已锁定 - username={}, 剩余锁定时间={}分钟", dto.getUsername(), remainingTime);
            throw new BizException(ErrorCode.ACCOUNT_LOCKED, remainingTime);
        }
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            log.warn("[登录] 用户不存在 - username={}", dto.getUsername());
            loginSecurityService.recordLoginFailure(dto.getUsername());
            throw new BizException(ErrorCode.INVALID_CREDENTIALS);
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            log.warn("[登录] 密码错误 - username={}, userId={}", dto.getUsername(), user.getId());
            loginSecurityService.recordLoginFailure(dto.getUsername());
            throw new BizException(ErrorCode.INVALID_CREDENTIALS);
        }

        if (user.getStatus().equals(StatusEnum.DISABLED)) {
            log.warn("[登录] 账号已禁用 - username={}, userId={}", dto.getUsername(), user.getId());
            throw new BizException(ErrorCode.USER_DISABLED);
        }

        // 登录成功，清除失败记录
        loginSecurityService.clearLoginFailure(dto.getUsername());

        String roleString = convertRoleToString(user.getRole());
        String token = jwtUtil.generateToken(user.getId(), roleString);
        log.info("[登录] 用户登录成功 - userId={}, username={}, role={}", user.getId(), user.getUsername(), roleString);
        
        return LoginVO.builder()
                .token(token)
                .user(toUserVO(user))
                .build();
    }

    @Override
    public UserVO getCurrentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        return toUserVO(user);
    }

    @Override
    public void updatePassword(Long userId, UpdatePasswordDTO dto) {
        log.info("[修改密码] 修改密码请求 - userId={}", userId);
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.error("[修改密码] 用户不存在 - userId={}", userId);
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            log.warn("[修改密码] 旧密码错误 - userId={}", userId);
            throw new BizException(ErrorCode.INVALID_CREDENTIALS);
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(user);
        log.info("[修改密码] 密码修改成功 - userId={}", userId);
    }

    @Override
    public void updateProfile(Long userId, UpdateProfileDTO dto) {
        log.info("[更新资料] 更新用户资料请求 - userId={}", userId);
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.error("[更新资料] 用户不存在 - userId={}", userId);
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        if (dto.getUsername() != null && !dto.getUsername().trim().isEmpty()) {
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getUsername, dto.getUsername()).ne(User::getId, userId);
            if (userMapper.selectCount(wrapper) > 0) {
                log.warn("[更新资料] 用户名已存在 - userId={}, username={}", userId, dto.getUsername());
                throw new BizException(ErrorCode.USERNAME_EXISTS);
            }
            user.setUsername(dto.getUsername().trim());
        }

        if (dto.getGender() != null) {
            user.setGender(dto.getGender());
        }

        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail().trim());
        }

        if (dto.getAvatar() != null) {
            user.setAvatar(dto.getAvatar());
        }

        userMapper.updateById(user);
        log.info("[更新资料] 用户资料更新成功 - userId={}", userId);
    }

    @Override
    public LoginVO refreshToken(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(ErrorCode.USER_DISABLED);
        }
        String newToken = jwtUtil.generateToken(user.getId(), convertRoleToString(user.getRole()));
        return LoginVO.builder()
                .token(newToken)
                .user(toUserVO(user))
                .build();
    }

    private UserVO toUserVO(User user) {
        BigDecimal rechargeBalance = user.getRechargeBalance() != null ? user.getRechargeBalance() : BigDecimal.ZERO;
        BigDecimal giftBalance = user.getGiftBalance() != null ? user.getGiftBalance() : BigDecimal.ZERO;
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(convertRoleToString(user.getRole()))
                .balance(rechargeBalance.add(giftBalance))
                .rechargeBalance(rechargeBalance)
                .giftBalance(giftBalance)
                .status(user.getStatus())
                .gender(user.getGender())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .penName(user.getPenName())
                .createTime(user.getCreateTime())
                .build();
    }

    private String convertRoleToString(Integer role) {
        if (role == null) return Constants.ROLE_USER;
        if (Constants.ROLE_CODE_USER == role) return Constants.ROLE_USER;
        if (Constants.ROLE_CODE_AUTHOR == role) return Constants.ROLE_AUTHOR;
        if (Constants.ROLE_CODE_ADMIN == role) return Constants.ROLE_ADMIN;
        return Constants.ROLE_USER;
    }
}
