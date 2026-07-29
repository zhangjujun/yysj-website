package com.yysj.modules.portfolio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 作品创建DTO
 */
@Data
public class PortfolioCreateDTO {

    /** 作品名称 */
    @NotBlank(message = "作品名称不能为空")
    @Size(min = 2, max = 100, message = "作品名称长度需在2-100字符之间")
    private String title;

    /** 分类 */
    @NotBlank(message = "分类不能为空")
    private String category;

    /** 封面图URL */
    private String coverImage;

    /** 简介 */
    @Size(max = 200, message = "简介长度不能超过200字符")
    private String brief;

    /** 设计说明 */
    private String description;

    /** 排序权重 */
    private Integer sort = 0;

    /** 状态（0=草稿，1=已发布） */
    private Integer status = 0;
}
