package com.yysj.modules.site.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yysj.modules.portfolio.dao.PortfolioDao;
import com.yysj.modules.portfolio.entity.Portfolio;
import com.yysj.modules.site.service.SiteSeoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * SEO Service 实现
 * 生成 sitemap.xml
 */
@Service
@RequiredArgsConstructor
public class SiteSeoServiceImpl implements SiteSeoService {

    private final PortfolioDao portfolioDao;

    /** 网站域名，用于生成 sitemap URL */
    @Value("${site.domain:https://www.yysj.com}")
    private String siteDomain;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public String getSitemapXml() {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");

        // 首页
        xml.append(buildUrl("/", LocalDate.now(), "1.0"));

        // 联系页面
        xml.append(buildUrl("/contact-us", LocalDate.now(), "0.6"));

        // 作品详情页
        List<Portfolio> works = portfolioDao.selectList(new LambdaQueryWrapper<Portfolio>()
                .eq(Portfolio::getStatus, 1)
                .eq(Portfolio::getIsDeleted, 0)
                .orderByDesc(Portfolio::getPublishTime));

        for (Portfolio work : works) {
            String lastmod = work.getPublishTime() != null
                    ? work.getPublishTime().toLocalDate().format(DATE_FORMATTER)
                    : LocalDate.now().format(DATE_FORMATTER);
            xml.append(buildUrl("/works/" + work.getId(), lastmod, "0.8"));
        }

        xml.append("</urlset>");
        return xml.toString();
    }

    private String buildUrl(String path, LocalDate lastmod, String priority) {
        return "  <url>\n" +
               "    <loc>" + siteDomain + path + "</loc>\n" +
               "    <lastmod>" + lastmod.format(DATE_FORMATTER) + "</lastmod>\n" +
               "    <changefreq>weekly</changefreq>\n" +
               "    <priority>" + priority + "</priority>\n" +
               "  </url>\n";
    }
}
