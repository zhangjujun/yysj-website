package com.yysj.modules.site.vo;

import com.yysj.modules.partner.vo.SitePartnerVO;
import com.yysj.modules.portfolio.vo.PortfolioCardVO;
import lombok.Data;

import java.util.List;

/**
 * 首页聚合响应 VO
 */
@Data
public class SiteHomeVO {

    /** Hero背景图URL */
    private String heroImage;

    /** Hero标题 */
    private String heroTitle;

    /** Hero副标题 */
    private String heroSubtitle;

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

    /** 精选作品列表 */
    private List<PortfolioCardVO> featuredWorks;

    /** 合作伙伴列表 */
    private List<SitePartnerVO> partners;
}
