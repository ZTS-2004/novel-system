package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.common.Constants;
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

    @Override
    public LoginVO register(RegisterDTO dto) {
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty()) {
            throw new BizException(400, "用户名不能为空");
        }
        
        if (dto.getPassword() == null || dto.getPassword().trim().isEmpty()) {
            throw new BizException(400, "密码不能为空");
        }
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BizException(4011, "用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(String.valueOf(Constants.ROLE_CODE_USER));
        user.setRechargeBalance(BigDecimal.ZERO);
        user.setGiftBalance(BigDecimal.ZERO);
        user.setStatus(StatusEnum.NORMAL);
        userMapper.insert(user);

        String token = jwtUtil.generateToken(user.getId(), Constants.ROLE_USER);
        return LoginVO.builder()
                .token(token)
                .user(toUserVO(user))
                .build();
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new BizException(4012, "用户名或密码错误");
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(4012, "用户名或密码错误");
        }

        if (user.getStatus().equals(StatusEnum.DISABLED)) {
            throw new BizException(4010, "账号已禁用");
        }

        String roleString = convertRoleToString(user.getRole());
        String token = jwtUtil.generateToken(user.getId(), roleString);
        return LoginVO.builder()
                .token(token)
                .user(toUserVO(user))
                .build();
    }

    @Override
    public UserVO getCurrentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        return toUserVO(user);
    }

    @Override
    public void updatePassword(Long userId, UpdatePasswordDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }

        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BizException(400, "旧密码错误");
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    public void updateProfile(Long userId, UpdateProfileDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }

        if (dto.getUsername() != null && !dto.getUsername().trim().isEmpty()) {
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getUsername, dto.getUsername()).ne(User::getId, userId);
            if (userMapper.selectCount(wrapper) > 0) {
                throw new BizException(4011, "用户名已存在");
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
    }

    @Override
    public LoginVO refreshToken(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "账号已被禁用");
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

    private String convertRoleToString(String role) {
        if (role == null) return Constants.ROLE_USER;
        if (Constants.ROLE_CODE_USER == Integer.parseInt(role)) return Constants.ROLE_USER;
        if (Constants.ROLE_CODE_AUTHOR == Integer.parseInt(role)) return Constants.ROLE_AUTHOR;
        if (Constants.ROLE_CODE_ADMIN == Integer.parseInt(role)) return Constants.ROLE_ADMIN;
        return Constants.ROLE_USER;
    }
}
