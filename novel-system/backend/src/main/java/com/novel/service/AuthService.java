package com.novel.service;

import com.novel.dto.UpdatePasswordDTO;
import com.novel.dto.UpdateProfileDTO;
import com.novel.vo.LoginVO;
import com.novel.vo.UserVO;

public interface AuthService {
    LoginVO register(com.novel.dto.RegisterDTO dto);
    LoginVO login(com.novel.dto.LoginDTO dto);
    UserVO getCurrentUser(Long userId);
    void updatePassword(Long userId, UpdatePasswordDTO dto);
    void updateProfile(Long userId, UpdateProfileDTO dto);
    LoginVO refreshToken(Long userId);
}