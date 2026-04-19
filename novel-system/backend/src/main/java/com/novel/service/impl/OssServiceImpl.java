package com.novel.service.impl;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.novel.config.OssConfig;
import com.novel.exception.BizException;
import com.novel.service.OssService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@Slf4j
public class OssServiceImpl implements OssService {

    @Autowired
    private OssConfig ossConfig;

    @Override
    public String uploadFile(MultipartFile file, String dir) {
        if (!ossConfig.isEnabled()) {
            throw new BizException(500, "OSS未启用，请联系管理员配置");
        }

        if (file == null || file.isEmpty()) {
            throw new BizException(400, "请选择要上传的文件");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BizException(400, "文件格式不正确");
        }

        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!isAllowedType(extension)) {
            throw new BizException(400, "文件格式不支持，仅支持jpg、jpeg、png、gif格式");
        }

        long maxSize = 5 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            throw new BizException(400, "文件大小超过限制，最大支持5MB");
        }

        OSS ossClient = null;
        try {
            ossClient = new OSSClientBuilder().build(
                    ossConfig.getEndpoint(),
                    ossConfig.getAccessKeyId(),
                    ossConfig.getAccessKeySecret()
            );

            String newFilename = generateFileName(extension);
            String objectName = dir + "/" + newFilename;

            InputStream inputStream = file.getInputStream();
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(getContentType(extension));

            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossConfig.getBucketName(),
                    objectName,
                    inputStream,
                    metadata
            );

            ossClient.putObject(putObjectRequest);

            String url = buildOssUrl(objectName);
            log.info("OSS文件上传成功: {}, URL: {}", objectName, url);
            return url;

        } catch (OSSException e) {
            log.error("OSS上传失败 - Bucket: {}, Error: {}", ossConfig.getBucketName(), e.getErrorMessage(), e);
            throw new BizException(500, "文件上传失败：" + e.getErrorMessage());
        } catch (ClientException e) {
            log.error("OSS客户端异常: {}", e.getMessage(), e);
            throw new BizException(500, "文件上传失败，请稍后重试");
        } catch (IOException e) {
            log.error("文件读取失败: {}", e.getMessage(), e);
            throw new BizException(500, "文件读取失败");
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    private boolean isAllowedType(String extension) {
        return "jpg".equals(extension) || "jpeg".equals(extension)
                || "png".equals(extension) || "gif".equals(extension);
    }

    private String generateFileName(String extension) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return timestamp + "_" + uuid + "." + extension;
    }

    private String buildOssUrl(String objectName) {
        if (ossConfig.getDomain() != null && !ossConfig.getDomain().isEmpty()) {
            return ossConfig.getDomain().replaceAll("/$", "") + "/" + objectName;
        }
        return "https://" + ossConfig.getBucketName() + "." + ossConfig.getEndpoint() + "/" + objectName;
    }

    private String getContentType(String extension) {
        return switch (extension) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            default -> "application/octet-stream";
        };
    }
}
