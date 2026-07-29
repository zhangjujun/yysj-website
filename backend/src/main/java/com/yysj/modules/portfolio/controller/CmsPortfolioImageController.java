package com.yysj.modules.portfolio.controller;

import com.yysj.common.Result;
import com.yysj.modules.portfolio.dto.AddImageRequest;
import com.yysj.modules.portfolio.dto.PortfolioImageDTO;
import com.yysj.modules.portfolio.dto.UpdateImageSortRequest;
import com.yysj.modules.portfolio.entity.PortfolioImage;
import com.yysj.modules.portfolio.service.PortfolioImageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CMS作品图片管理接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/cms/portfolio/images")
@RequiredArgsConstructor
public class CmsPortfolioImageController {

    private final PortfolioImageService portfolioImageService;

    /**
     * 新增详情图片
     */
    @PostMapping
    public Result<PortfolioImageDTO> addImage(@Valid @RequestBody AddImageRequest request) {
        portfolioImageService.saveImage(request.getPortfolioId(), request.getImageUrl());

        // 查询刚插入的图片
        List<PortfolioImage> images = portfolioImageService.listByPortfolioId(request.getPortfolioId());
        PortfolioImage latest = images.stream()
                .filter(img -> request.getImageUrl().equals(img.getImageUrl()))
                .findFirst()
                .orElse(null);

        PortfolioImageDTO dto = new PortfolioImageDTO();
        if (latest != null) {
            dto.setId(latest.getId());
            dto.setPortfolioId(latest.getPortfolioId());
            dto.setImageUrl(latest.getImageUrl());
            dto.setImageThumb(latest.getImageThumb());
            dto.setSort(latest.getSort());
        }

        log.info("CMS_OPER: 新增详情图片, portfolioId={}, imageUrl={}", request.getPortfolioId(), request.getImageUrl());
        return Result.ok(dto);
    }

    /**
     * 删除详情图片
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteImage(@PathVariable Long id) {
        portfolioImageService.deleteImage(id);
        log.info("CMS_OPER: 删除详情图片, id={}", id);
        return Result.ok(null);
    }

    /**
     * 批量更新图片排序
     */
    @PutMapping("/sort")
    public Result<?> updateSort(@Valid @RequestBody UpdateImageSortRequest request) {
        portfolioImageService.updateImageSort(request.getImageIds());
        log.info("CMS_OPER: 批量更新图片排序, imageIds={}", request.getImageIds());
        return Result.ok(null);
    }
}
