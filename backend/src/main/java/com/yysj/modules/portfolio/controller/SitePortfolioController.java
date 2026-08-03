package com.yysj.modules.portfolio.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yysj.common.Result;
import com.yysj.modules.portfolio.service.PortfolioService;
import com.yysj.modules.portfolio.vo.PortfolioCardVO;
import com.yysj.modules.portfolio.vo.SitePortfolioDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前台作品展示接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class SitePortfolioController {

    private final PortfolioService portfolioService;

    /**
     * 前台作品列表
     */
    @GetMapping("/portfolio")
    public Result<Page<PortfolioCardVO>> page(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "12") Integer pageSize
    ) {
        Page<PortfolioCardVO> result = portfolioService.sitePage(category, pageNum, pageSize);
        return Result.ok(result);
    }

    /**
     * 前台作品详情
     */
    @GetMapping("/portfolio/{id}")
    public Result<SitePortfolioDetailVO> detail(@PathVariable Long id) {
        SitePortfolioDetailVO detail = portfolioService.siteDetail(id);
        return Result.ok(detail);
    }

    /**
     * 首页精选作品九宫格
     */
    @GetMapping("/featured-works")
    public Result<List<PortfolioCardVO>> featuredWorks() {
        List<PortfolioCardVO> result = portfolioService.siteFeaturedWorks();
        return Result.ok(result);
    }
}
