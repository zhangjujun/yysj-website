package com.yysj.modules.portfolio.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yysj.common.Result;
import com.yysj.config.JwtConfig;
import com.yysj.modules.cmsuser.entity.CmsUser;
import com.yysj.modules.cmsuser.service.CmsUserService;
import com.yysj.modules.portfolio.dto.*;
import com.yysj.modules.portfolio.service.PortfolioService;
import com.yysj.modules.portfolio.vo.CmsPortfolioDetailVO;
import com.yysj.modules.portfolio.vo.PortfolioListItemVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * CMS作品管理接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/cms/portfolio")
@RequiredArgsConstructor
public class CmsPortfolioController {

    private final PortfolioService portfolioService;
    private final JwtConfig jwtConfig;
    private final CmsUserService cmsUserService;

    /**
     * CMS作品列表（分页）
     */
    @GetMapping
    public Result<Page<PortfolioListItemVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword
    ) {
        Page<PortfolioListItemVO> page = portfolioService.page(pageNum, pageSize, category, status, keyword);
        return Result.ok(page);
    }

    /**
     * 新建作品
     */
    @PostMapping
    public Result<?> create(@Valid @RequestBody PortfolioCreateDTO dto) {
        Long creatorId = getCurrentUserId();
        portfolioService.create(dto, creatorId);
        log.info("CMS_OPER: 创建作品, title={}, operatorId={}", dto.getTitle(), creatorId);
        return Result.ok(null);
    }

    /**
     * 编辑作品
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody PortfolioUpdateDTO dto) {
        portfolioService.update(id, dto);
        log.info("CMS_OPER: 编辑作品, id={}, operatorId={}", id, getCurrentUserId());
        return Result.ok(null);
    }

    /**
     * 删除作品
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        portfolioService.delete(id);
        log.info("CMS_OPER: 删除作品, id={}, operatorId={}", id, getCurrentUserId());
        return Result.ok(null);
    }

    /**
     * 发布/下架作品
     */
    @PutMapping("/{id}/status")
    public Result<?> updateStatus(@PathVariable Long id, @RequestBody UpdateStatusRequest request) {
        Long operatorId = getCurrentUserId();
        portfolioService.updateStatus(id, request.getStatus(), operatorId);
        log.info("CMS_OPER: 更新状态, id={}, status={}, operatorId={}", id, request.getStatus(), operatorId);
        return Result.ok(null);
    }

    /**
     * 设为/取消精选
     */
    @PutMapping("/{id}/featured")
    public Result<?> updateFeatured(@PathVariable Long id, @RequestBody UpdateFeaturedRequest request) {
        Long operatorId = getCurrentUserId();
        portfolioService.updateFeatured(id, request.getIsFeatured());
        log.info("CMS_OPER: 更新精选, id={}, isFeatured={}, operatorId={}", id, request.getIsFeatured(), operatorId);
        return Result.ok(null);
    }

    /**
     * 调整排序权重
     */
    @PutMapping("/{id}/sort")
    public Result<?> updateSort(@PathVariable Long id, @RequestBody UpdateSortRequest request) {
        portfolioService.updateSort(id, request.getSort());
        log.info("CMS_OPER: 更新排序, id={}, sort={}, operatorId={}", id, request.getSort(), getCurrentUserId());
        return Result.ok(null);
    }

    /**
     * 作品详情
     */
    @GetMapping("/{id}")
    public Result<CmsPortfolioDetailVO> detail(@PathVariable Long id) {
        CmsPortfolioDetailVO detail = portfolioService.detail(id);
        return Result.ok(detail);
    }

    /**
     * 从JWT获取当前用户ID
     */
    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getCredentials() != null) {
            String token = auth.getCredentials().toString();
            String username = jwtConfig.getUsernameFromToken(token);
            CmsUser user = cmsUserService.findByUsername(username);
            if (user != null) {
                return user.getId();
            }
        }
        return null;
    }
}
