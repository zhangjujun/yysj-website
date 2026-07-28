package com.yysj.modules.upload.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 预签名请求DTO
 */
@Data
public class PresignRequest {

    /** 原文件名（含扩展名） */
    @NotBlank(message = "文件名不能为空")
    private String filename;

    /** MIME类型 */
    @NotBlank(message = "文件类型不能为空")
    private String contentType;
}
