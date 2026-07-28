package com.yysj.modules.upload.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预签名响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PresignResponse {

    /** 预签名上传地址（PUT请求上传到此处） */
    private String uploadUrl;

    /** 上传成功后的CDN访问地址 */
    private String accessUrl;

    /** uploadUrl有效秒数 */
    private long expiresIn;
}
