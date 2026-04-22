package com.novel.service;

import org.springframework.web.multipart.MultipartFile;

public interface UploadService {
    String uploadCover(MultipartFile file, Long userId, String role);
    String uploadAvatar(MultipartFile file, Long userId);
    String uploadFeedbackImage(MultipartFile file, Long userId);
    String uploadNewsImage(MultipartFile file);
    String getRandomCover();
}
