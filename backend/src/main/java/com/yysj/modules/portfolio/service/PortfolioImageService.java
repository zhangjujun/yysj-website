package com.yysj.modules.portfolio.service;

import com.yysj.modules.portfolio.entity.PortfolioImage;

import java.util.List;

/**
 * 作品图片服务接口
 */
public interface PortfolioImageService {

    /**
     * 保存图片
     */
    void saveImage(Long portfolioId, String imageUrl);

    /**
     * 删除图片
     */
    void deleteImage(Long imageId);

    /**
     * 批量更新图片排序
     */
    void updateImageSort(List<Long> imageIds);

    /**
     * 按作品ID查询图片列表
     */
    List<PortfolioImage> listByPortfolioId(Long portfolioId);
}
