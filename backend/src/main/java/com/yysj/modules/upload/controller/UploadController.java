package com.yysj.modules.upload.controller;

import com.yysj.common.Result;
import com.yysj.modules.upload.dto.PresignRequest;
import com.yysj.modules.upload.dto.PresignResponse;
import com.yysj.modules.upload.service.IUploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 上传控制器
 * 图片上传预签名URL生成
 */
@Tag(name = "文件上传", description = "图片上传预签名URL接口")
@RestController
@RequestMapping("/api/v1/upload")
@RequiredArgsConstructor
public class UploadController {

    private final IUploadService uploadService;

    @Operation(summary = "获取图片上传预签名URL", description = "前端上传图片前先请求此接口，获得预签名URL后直接上传到COS")
    @PostMapping("/presign")
    public Result<PresignResponse> generatePresignedUrl(@Valid @RequestBody PresignRequest request) {
        PresignResponse response = uploadService.generatePresignedUrl(request);
        return Result.ok(response);
    }
}
