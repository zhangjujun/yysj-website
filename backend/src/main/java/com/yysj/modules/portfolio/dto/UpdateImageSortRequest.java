package com.yysj.modules.portfolio.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 批量更新图片排序请求
 */
@Data
public class UpdateImageSortRequest {

    @NotEmpty(message = "图片ID列表不能为空")
    private List<Long> imageIds;
}
