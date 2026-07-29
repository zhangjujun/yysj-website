package com.yysj.modules.portfolio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 新增详情图片请求
 */
@Data
public class AddImageRequest {

    @NotNull(message = "作品ID不能为空")
    private Long portfolioId;

    @NotBlank(message = "图片URL不能为空")
    private String imageUrl;
}
