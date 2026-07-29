package com.yysj.modules.partner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 编辑合作伙伴请求DTO
 * 注意：name 字段不可修改，不在此DTO中
 */
@Data
public class PartnerUpdateDTO {

    /** Logo URL */
    @NotBlank(message = "Logo不能为空")
    private String logoUrl;

    /** 官网链接 */
    @Pattern(regexp = "^(https?://.*)?$", message = "官网链接必须以 http:// 或 https:// 开头")
    @Size(max = 200, message = "官网链接不能超过200字符")
    private String website;

    /** 排序权重 */
    private Integer sort;
}
