package com.yysj.modules.site.controller;

import com.yysj.common.Result;
import com.yysj.modules.site.service.SiteHomeService;
import com.yysj.modules.site.vo.SiteHomeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 前台首页聚合接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/site")
@RequiredArgsConstructor
public class SiteHomeController {

    private final SiteHomeService siteHomeService;

    /**
     * 获取首页聚合数据（公开，无需认证）
     * 返回 Hero配置 + 精选作品 + 合作伙伴
     */
    @GetMapping("/home")
    public Result<SiteHomeVO> getHomeData() {
        return Result.ok(siteHomeService.getHomeData());
    }
}
