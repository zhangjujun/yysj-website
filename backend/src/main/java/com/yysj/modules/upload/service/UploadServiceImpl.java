package com.yysj.modules.upload.service;

import com.yysj.common.BusinessException;
import com.yysj.common.ErrorCode;
import com.yysj.modules.upload.dto.PresignRequest;
import com.yysj.modules.upload.dto.PresignResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 上传服务实现
 */
@Slf4j
@Service
public class UploadServiceImpl implements IUploadService {

    /** 允许的图片格式 */
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    /** 允许的扩展名 */
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg", ".jpeg",
            ".png",
            ".webp"
    );

    /** 最大文件大小（字节） */
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    /** 预签名URL有效期（秒） */
    private static final long PRESIGN_EXPIRY_SECONDS = 900; // 15分钟

    @Value("${cos.secret-id:}")
    private String cosSecretId;

    @Value("${cos.secret-key:}")
    private String cosSecretKey;

    @Value("${cos.bucket:}")
    private String cosBucket;

    @Value("${cos.region:}")
    private String cosRegion;

    @Value("${cos.base-url:}")
    private String cosBaseUrl;

    @Override
    public PresignResponse generatePresignedUrl(PresignRequest request) {
        String filename = request.getFilename();
        String contentType = request.getContentType();

        // 1. 校验文件格式
        validateFileFormat(filename, contentType);

        // 2. 生成COS预签名URL
        // 注意：此处为骨架实现，实际使用腾讯云COS SDK生成预签名URL
        String key = generateStorageKey(filename);
        String uploadUrl = generateUploadUrl(key, contentType);
        String accessUrl = cosBaseUrl + "/" + key;

        log.info("生成预签名URL: filename={}, contentType={}, accessUrl={}", filename, contentType, accessUrl);

        return new PresignResponse(uploadUrl, accessUrl, PRESIGN_EXPIRY_SECONDS);
    }

    /**
     * 校验文件格式
     */
    private void validateFileFormat(String filename, String contentType) {
        // 校验contentType
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BusinessException(ErrorCode.UNSUPPORTED_IMAGE_FORMAT, "仅支持 JPG、PNG、WebP 格式");
        }

        // 校验扩展名
        String lowerFilename = filename.toLowerCase();
        boolean hasValidExtension = ALLOWED_EXTENSIONS.stream().anyMatch(lowerFilename::endsWith);
        if (!hasValidExtension) {
            throw new BusinessException(ErrorCode.UNSUPPORTED_IMAGE_FORMAT, "仅支持 JPG、PNG、WebP 格式");
        }

        // 检查是否是伪装成图片的文件（如.exe伪装成.jpg）
        if (contentType.startsWith("image/")) {
            // image/* 但不在允许列表
            if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
                throw new BusinessException(ErrorCode.UNSUPPORTED_MEDIA_TYPE, "不支持的媒体类型");
            }
        } else {
            // 非image/*类型
            throw new BusinessException(ErrorCode.UNSUPPORTED_MEDIA_TYPE, "不支持的媒体类型");
        }
    }

    /**
     * 生成存储Key
     */
    private String generateStorageKey(String filename) {
        // 格式: images/yyyyMMddHHmmss_originalname
        String timestamp = String.valueOf(System.currentTimeMillis());
        String[] parts = filename.split("\\.");
        String ext = parts.length > 1 ? "." + parts[parts.length - 1] : "";
        return "images/" + timestamp + "_" + filename.hashCode() + ext;
    }

    /**
     * 生成预签名上传URL
     * 注意：此处为骨架实现，实际调用腾讯云COS SDK
     * 真实实现示例：
     * COSCredentials credentials = new BasicCOSCredentials(secretId, secretKey);
     * COSClient cosClient = new COSClient(credentials, new ClientConfig(region));
     * PresignedURLRequest request = new PresignedURLRequest(bucket, key, HttpMethodName.PUT);
     * request.setExpiration(new Date(System.currentTimeMillis() + 900000));
     * URL url = cosClient.generatePresignedURL(request);
     */
    private String generateUploadUrl(String key, String contentType) {
        // 骨架实现 - 返回模拟URL
        // 实际实现需要使用腾讯云COS SDK
        return String.format("%s/%s?policy=&signature=&expires=%d",
                cosBaseUrl, key, System.currentTimeMillis() / 1000 + PRESIGN_EXPIRY_SECONDS);
    }
}
