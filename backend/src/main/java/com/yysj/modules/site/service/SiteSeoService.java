package com.yysj.modules.site.service;

/**
 * SEO Service 接口
 * 提供 sitemap.xml 生成
 */
public interface SiteSeoService {

    /**
     * 生成 sitemap.xml 内容
     * @return XML 格式字符串
     */
    String getSitemapXml();
}
