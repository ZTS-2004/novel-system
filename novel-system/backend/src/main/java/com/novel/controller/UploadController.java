package com.novel.controller;

import com.novel.common.Result;
import com.novel.exception.BizException;
import com.novel.service.UploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("")
public class UploadController {

    @Autowired
    private UploadService uploadService;

    @PostMapping("/upload/cover")
    public Result<String> uploadCover(
            @RequestParam("file") MultipartFile file,
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("role") String role) {
        if (!"AUTHOR".equals(role) && !"ADMIN".equals(role)) {
            throw new BizException(403, "只有作者或管理员才能上传封面");
        }
        return Result.created(uploadService.uploadCover(file, userId, role));
    }

    @PostMapping("/upload/avatar")
    public Result<String> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            @RequestAttribute("userId") Long userId) {
        return Result.created(uploadService.uploadAvatar(file, userId));
    }

    @PostMapping("/upload/feedback")
    public Result<String> uploadFeedbackImage(
            @RequestParam("file") MultipartFile file,
            @RequestAttribute("userId") Long userId) {
        return Result.created(uploadService.uploadFeedbackImage(file, userId));
    }

    @PostMapping("/admin/upload")
    public Result<String> adminUpload(
            @RequestParam("file") MultipartFile file,
            @RequestAttribute("role") String role) {
        if (!"ADMIN".equals(role)) {
            throw new BizException(403, "只有管理员才能上传");
        }
        return Result.created(uploadService.uploadNewsImage(file));
    }

    @GetMapping("/upload/random-cover")
    public Result<String> getRandomCover() {
        return Result.success(uploadService.getRandomCover());
    }
}
