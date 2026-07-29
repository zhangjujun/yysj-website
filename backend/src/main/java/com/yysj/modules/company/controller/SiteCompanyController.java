package com.yysj.modules.company.controller;

import com.yysj.common.Result;
import com.yysj.modules.company.service.ICompanyService;
import com.yysj.modules.company.vo.SiteCompanyVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 前台公司信息公开接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/site/company")
@RequiredArgsConstructor
public class SiteCompanyController {

    private final ICompanyService companyService;

    /**
     * 获取公司信息（公开，不含wechatQrcode）
     * 无需认证
     */
    @GetMapping
    public Result<SiteCompanyVO> getCompanyInfo() {
        return Result.ok(companyService.getSiteCompanyInfo());
    }
}
