package com.yysj.modules.partner.vo;

import lombok.Data;

/**
 * 前台合作伙伴公开VO
 */
@Data
public class SitePartnerVO {

    private Long id;

    /** 合作伙伴名称 */
    private String name;

    /** Logo URL */
    private String logoUrl;

    /** 官网链接 */
    private String website;
}
