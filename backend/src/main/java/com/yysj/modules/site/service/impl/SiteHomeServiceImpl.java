package com.yysj.modules.site.service.impl;

import com.yysj.modules.company.service.ICompanyService;
import com.yysj.modules.company.vo.SiteCompanyVO;
import com.yysj.modules.partner.service.IPartnerService;
import com.yysj.modules.partner.vo.SitePartnerVO;
import com.yysj.modules.portfolio.service.PortfolioService;
import com.yysj.modules.portfolio.vo.PortfolioCardVO;
import com.yysj.modules.site.service.SiteHomeService;
import com.yysj.modules.site.vo.SiteHomeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 首页聚合 Service 实现
 */
@Service
@RequiredArgsConstructor
public class SiteHomeServiceImpl implements SiteHomeService {

    private final ICompanyService companyService;
    private final PortfolioService portfolioService;
    private final IPartnerService partnerService;

    @Override
    public SiteHomeVO getHomeData() {
        SiteHomeVO vo = new SiteHomeVO();

        // 1. 公司信息（Hero配置 + 联系信息）
        SiteCompanyVO company = companyService.getSiteCompanyInfo();
        vo.setHeroImage(company.getHeroImage());
        vo.setHeroTitle(company.getHeroTitle());
        vo.setHeroSubtitle(company.getHeroSubtitle());
        vo.setCompanyName(company.getCompanyName());
        vo.setIntro(company.getIntro());
        vo.setPhone(company.getPhone());
        vo.setEmail(company.getEmail());
        vo.setAddress(company.getAddress());

        // 2. 精选作品（FEAT-006）
        List<PortfolioCardVO> featuredWorks = portfolioService.siteFeaturedWorks();
        vo.setFeaturedWorks(featuredWorks);

        // 3. 合作伙伴
        List<SitePartnerVO> partners = partnerService.listSitePartners();
        vo.setPartners(partners);

        return vo;
    }
}
