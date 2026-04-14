package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.novel.common.enums.RoleEnum;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.UserMapper;
import com.novel.service.UploadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Service
public class UploadServiceImpl implements UploadService {

    private static final Logger log = LoggerFactory.getLogger(UploadServiceImpl.class);

    @Value("${upload.path}")
    private String uploadPath;

    @Autowired
    private UserMapper userMapper;

    private static final List<String> ALLOWED_TYPES = Arrays.asList("jpg", "jpeg", "png");
    private static final long MAX_SIZE = 2 * 1024 * 1024;

    @Override
    public String uploadCover(MultipartFile file, Long userId, String role) {
        if (role == null || (!"AUTHOR".equals(role) && !"ADMIN".equals(role))) {
            throw new BizException(403, "无权限，仅作者或管理员可上传封面");
        }

        if (file == null || file.isEmpty()) {
            throw new BizException(400, "请选择要上传的文件");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BizException(4015, "文件格式不正确，仅支持JPG/PNG格式");
        }

        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_TYPES.contains(extension)) {
            throw new BizException(4015, "文件格式不支持，仅支持JPG/PNG格式");
        }

        if (file.getSize() > MAX_SIZE) {
            throw new BizException(4016, "文件大小超过限制，最大支持2MB");
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String newFilename = userId + "_" + timestamp + "." + extension;

        File coverDir = new File(uploadPath, "covers");
        if (!coverDir.exists()) {
            coverDir.mkdirs();
        }

        File destFile = new File(coverDir, newFilename);
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            log.error("封面上传失败，用户ID: {}, 文件名: {}", userId, newFilename, e);
            throw new BizException(500, "文件上传失败：" + e.getMessage());
        }

        return "/upload/covers/" + newFilename;
    }

    @Override
    public String uploadAvatar(MultipartFile file, Long userId) {
        if (file == null || file.isEmpty()) {
            throw new BizException(400, "请选择要上传的文件");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BizException(4015, "文件格式不正确，仅支持JPG/PNG格式");
        }

        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_TYPES.contains(extension)) {
            throw new BizException(4015, "文件格式不支持，仅支持JPG/PNG格式");
        }

        if (file.getSize() > MAX_SIZE) {
            throw new BizException(4016, "文件大小超过限制，最大支持2MB");
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String newFilename = "avatar_" + userId + "_" + timestamp + "." + extension;

        File avatarDir = new File(uploadPath, "avatars");
        if (!avatarDir.exists()) {
            avatarDir.mkdirs();
        }

        File destFile = new File(avatarDir, newFilename);
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            throw new BizException(500, "文件上传失败，请稍后重试");
        }

        String avatarUrl = "/upload/avatars/" + newFilename;
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, userId).set(User::getAvatar, avatarUrl);
        userMapper.update(null, updateWrapper);

        return avatarUrl;
    }

    @Override
    public String uploadFeedbackImage(MultipartFile file, Long userId) {
        if (file == null || file.isEmpty()) {
            throw new BizException(400, "请选择要上传的文件");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BizException(400, "文件格式不正确，仅支持JPG/PNG格式");
        }

        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_TYPES.contains(extension)) {
            throw new BizException(400, "文件格式不支持，仅支持JPG/PNG格式");
        }

        long maxSize = 5 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            throw new BizException(400, "文件大小超过限制，最大支持5MB");
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String newFilename = "feedback_" + userId + "_" + timestamp + "." + extension;

        File feedbackDir = new File(uploadPath, "feedbacks");
        if (!feedbackDir.exists()) {
            feedbackDir.mkdirs();
        }

        File destFile = new File(feedbackDir, newFilename);
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            throw new BizException(500, "文件上传失败，请稍后重试");
        }

        return "/upload/feedbacks/" + newFilename;
    }

    @Override
    public String uploadNewsImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException(400, "请选择要上传的文件");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BizException(400, "文件格式不正确，仅支持JPG/PNG格式");
        }

        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_TYPES.contains(extension)) {
            throw new BizException(400, "文件格式不支持，仅支持JPG/PNG格式");
        }

        if (file.getSize() > MAX_SIZE) {
            throw new BizException(400, "文件大小超过限制，最大支持2MB");
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String newFilename = "news_" + timestamp + "." + extension;

        File newsDir = new File(uploadPath, "news");
        if (!newsDir.exists()) {
            newsDir.mkdirs();
        }

        File destFile = new File(newsDir, newFilename);
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            throw new BizException(500, "文件上传失败，请稍后重试");
        }

        return "/upload/news/" + newFilename;
    }
}
