package com.yysj.modules.site.controller;

import com.yysj.modules.site.service.SiteSeoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SEO 控制器
 * 提供 sitemap.xml
 */
@RestController
@RequestMapping("/api/v1/site")
@RequiredArgsConstructor
public class SiteSeoController {

    private final SiteSeoService siteSeoService;

    /**
     * sitemap.xml
     * 公开接口，无需认证
     */
    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String sitemap() {
        return siteSeoService.getSitemapXml();
    }
}
