package com.yysj.modules.partner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新建合作伙伴请求DTO
 */
@Data
public class PartnerCreateDTO {

    /** 合作伙伴名称 */
    @NotBlank(message = "合作伙伴名称不能为空")
    @Size(max = 100, message = "合作伙伴名称不能超过100字符")
    private String name;

    /** Logo URL */
    @NotBlank(message = "Logo不能为空")
    private String logoUrl;

    /** 官网链接 */
    @Pattern(regexp = "^(https?://.*)?$", message = "官网链接必须以 http:// 或 https:// 开头")
    @Size(max = 200, message = "官网链接不能超过200字符")
    private String website;

    /** 排序权重，默认0 */
    private Integer sort = 0;
}
