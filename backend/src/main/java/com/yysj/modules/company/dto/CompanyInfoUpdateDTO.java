package com.yysj.modules.company.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 公司信息更新请求DTO
 */
@Data
public class CompanyInfoUpdateDTO {

    /** 公司名称 */
    @NotBlank(message = "公司名称不能为空")
    @Size(max = 100, message = "公司名称不能超过100字符")
    private String companyName;

    /** 公司简介 */
    private String intro;

    /** 联系电话 */
    @Pattern(regexp = "(^1[3-9]\\d{9}$)|(^\\d{3,4}-\\d{7,8}$)", message = "联系电话格式不正确（手机号或固话）")
    private String phone;

    /** 联系邮箱 */
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "邮箱格式不正确")
    private String email;

    /** 公司地址 */
    @Size(max = 200, message = "公司地址不能超过200字符")
    private String address;

    /** 微信二维码URL */
    @Pattern(regexp = "^(https?://.*)?$", message = "微信二维码URL必须以 http:// 或 https:// 开头")
    private String wechatQrcode;

    /** Hero背景图URL */
    @Pattern(regexp = "^(https?://.*)?$", message = "Hero背景图URL必须以 http:// 或 https:// 开头")
    private String heroImage;

    /** Hero标题 */
    @Size(max = 100, message = "Hero标题不能超过100字符")
    private String heroTitle;

    /** Hero副标题 */
    @Size(max = 100, message = "Hero副标题不能超过100字符")
    private String heroSubtitle;
}
