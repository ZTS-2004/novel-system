package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.novel.config.OssConfig;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.UserMapper;
import com.novel.service.OssService;
import com.novel.service.UploadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class UploadServiceImpl implements UploadService {

    private static final Logger log = LoggerFactory.getLogger(UploadServiceImpl.class);

    @Value("${upload.path}")
    private String uploadPath;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OssService ossService;

    @Autowired
    private OssConfig ossConfig;

    private static final List<String> ALLOWED_TYPES = Arrays.asList("jpg", "jpeg", "png");
    private static final long MAX_SIZE = 2 * 1024 * 1024;
    private static final long MAX_FEEDBACK_SIZE = 5 * 1024 * 1024;

    @Override
    public String uploadCover(MultipartFile file, Long userId, String role) {
        if (role == null || (!"AUTHOR".equals(role) && !"ADMIN".equals(role))) {
            throw new BizException(403, "无权限，仅作者或管理员可上传封面");
        }

        if (file == null || file.isEmpty()) {
            throw new BizException(400, "请选择要上传的文件");
        }

        validateImageFile(file, ALLOWED_TYPES, MAX_SIZE);

        String extension = getFileExtension(file.getOriginalFilename());

        if (ossConfig.isEnabled()) {
            return ossService.uploadFile(file, "covers");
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

        validateImageFile(file, ALLOWED_TYPES, MAX_SIZE);

        if (ossConfig.isEnabled()) {
            String avatarUrl = ossService.uploadFile(file, "avatars");
            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(User::getId, userId).set(User::getAvatar, avatarUrl);
            userMapper.update(null, updateWrapper);
            return avatarUrl;
        }

        String extension = getFileExtension(file.getOriginalFilename());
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

        validateImageFile(file, ALLOWED_TYPES, MAX_FEEDBACK_SIZE);

        if (ossConfig.isEnabled()) {
            return ossService.uploadFile(file, "feedbacks");
        }

        String extension = getFileExtension(file.getOriginalFilename());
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

        validateImageFile(file, ALLOWED_TYPES, MAX_SIZE);

        if (ossConfig.isEnabled()) {
            return ossService.uploadFile(file, "news");
        }

        String extension = getFileExtension(file.getOriginalFilename());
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

    private void validateImageFile(MultipartFile file, List<String> allowedTypes, long maxSize) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BizException(400, "文件格式不正确");
        }

        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!allowedTypes.contains(extension)) {
            throw new BizException(400, "文件格式不支持，仅支持" + String.join("/", allowedTypes) + "格式");
        }

        if (file.getSize() > maxSize) {
            throw new BizException(400, "文件大小超过限制，最大支持" + (maxSize / 1024 / 1024) + "MB");
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }

    @Override
    public String getRandomCover() {
        // 使用相对路径，适配不同部署环境
        String picDir = System.getProperty("user.dir") + File.separator + "pic";

        try {
            List<File> imageFiles = Files.walk(Paths.get(picDir))
                    .filter(Files::isRegularFile)
                    .filter(p -> {
                        String name = p.toString().toLowerCase();
                        return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png");
                    })
                    .map(Path::toFile)
                    .collect(Collectors.toList());

            if (imageFiles.isEmpty()) {
                throw new BizException(404, "未找到可用的封面图片");
            }

            Random random = new Random();
            // 打乱列表顺序，避免总是从同一位置开始尝试
            java.util.Collections.shuffle(imageFiles, random);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
            String newFilename = "random_" + timestamp + ".jpg";

            File coversDir = new File(uploadPath, "covers");
            if (!coversDir.exists()) {
                coversDir.mkdirs();
            }

            File outputFile = new File(coversDir, newFilename);

            // 尝试读取图片，失败则重试下一张
            BufferedImage sourceImage = null;
            File selectedImage = null;
            List<String> failedFiles = new java.util.ArrayList<>();

            for (File imageFile : imageFiles) {
                try {
                    sourceImage = ImageIO.read(imageFile);
                    if (sourceImage != null && sourceImage.getWidth() > 0 && sourceImage.getHeight() > 0) {
                        selectedImage = imageFile;
                        log.info("成功选择封面图片: {}", imageFile.getName());
                        break;
                    }
                } catch (Exception e) {
                    log.warn("跳过无法读取的图片: {}, 原因: {}", imageFile.getName(), e.getMessage());
                }
                failedFiles.add(imageFile.getName());
            }

            if (sourceImage == null || selectedImage == null) {
                log.error("所有图片都无法读取，失败的文件: {}", failedFiles);
                throw new BizException(500, "所有封面图片都无法读取，请检查图片格式");
            }

            cropAndSaveImage(sourceImage, outputFile, 2.0 / 3.0);

            return "/upload/covers/" + newFilename;

        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取随机封面失败", e);
            throw new BizException(500, "获取随机封面失败：" + e.getMessage());
        }
    }

    private void cropAndSaveImage(BufferedImage sourceImage, File destFile, double targetRatio) throws IOException {
        int srcWidth = sourceImage.getWidth();
        int srcHeight = sourceImage.getHeight();
        double srcRatio = (double) srcWidth / srcHeight;

        int cropWidth, cropHeight, cropX, cropY;

        if (srcRatio > targetRatio) {
            cropHeight = srcHeight;
            cropWidth = (int) (srcHeight * targetRatio);
            cropX = (srcWidth - cropWidth) / 2;
            cropY = 0;
        } else {
            cropWidth = srcWidth;
            cropHeight = (int) (srcWidth / targetRatio);
            cropX = 0;
            cropY = (srcHeight - cropHeight) / 2;
        }

        BufferedImage croppedImage = new BufferedImage(cropWidth, cropHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = croppedImage.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(sourceImage, 0, 0, cropWidth, cropHeight, cropX, cropY, cropX + cropWidth, cropY + cropHeight, null);
        g.dispose();

        ImageIO.write(croppedImage, "jpg", destFile);
    }
}
