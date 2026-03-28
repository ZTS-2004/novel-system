package com.novel.controller;

import com.novel.common.Result;
import com.novel.dto.LoginDTO;
import com.novel.dto.RegisterDTO;
import com.novel.dto.UpdatePasswordDTO;
import com.novel.dto.UpdateProfileDTO;
import com.novel.service.AuthService;
import com.novel.vo.LoginVO;
import com.novel.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.created(authService.register(dto));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    @GetMapping("/me")
    public Result<UserVO> getCurrentUser(@RequestAttribute("userId") Long userId) {
        return Result.success(authService.getCurrentUser(userId));
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody UpdatePasswordDTO dto) {
        authService.updatePassword(userId, dto);
        return Result.noContent();
    }

    @PutMapping("/me/profile")
    public Result<Void> updateProfile(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody UpdateProfileDTO dto) {
        authService.updateProfile(userId, dto);
        return Result.noContent();
    }
}
