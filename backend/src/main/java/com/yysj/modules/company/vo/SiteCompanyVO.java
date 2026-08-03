package com.yysj.modules.company.vo;

import lombok.Data;

/**
 * 前台公司信息VO（不含wechatQrcode）
 */
@Data
public class SiteCompanyVO {

    /** 公司名称 */
    private String companyName;

    /** 联系电话 */
    private String phone;

    /** 联系邮箱 */
    private String email;

    /** 公司地址 */
    private String address;

    /** Hero背景图URL */
    private String heroImage;

    /** Hero标题 */
    private String heroTitle;

    /** Hero副标题 */
    private String heroSubtitle;

    /** 公司简介 */
    private String intro;
}
