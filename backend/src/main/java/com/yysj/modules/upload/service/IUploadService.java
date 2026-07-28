package com.yysj.modules.upload.service;

import com.yysj.modules.upload.dto.PresignRequest;
import com.yysj.modules.upload.dto.PresignResponse;

/**
 * 上传服务接口
 */
public interface IUploadService {

    /**
     * 生成图片上传预签名URL
     * @param request 预签名请求
     * @return 预签名响应（uploadUrl + accessUrl）
     */
    PresignResponse generatePresignedUrl(PresignRequest request);
}
