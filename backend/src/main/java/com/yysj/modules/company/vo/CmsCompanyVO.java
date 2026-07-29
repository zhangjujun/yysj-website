package com.yysj.modules.company.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * CMS公司信息VO（完整字段，含wechatQrcode）
 */
@Data
public class CmsCompanyVO {

    private Long id;

    /** 公司名称 */
    private String companyName;

    /** 公司简介 */
    private String intro;

    /** 联系电话 */
    private String phone;

    /** 联系邮箱 */
    private String email;

    /** 公司地址 */
    private String address;

    /** 微信二维码URL */
    private String wechatQrcode;

    /** Hero背景图URL */
    private String heroImage;

    /** Hero标题 */
    private String heroTitle;

    /** Hero副标题 */
    private String heroSubtitle;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
