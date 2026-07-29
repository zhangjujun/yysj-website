package com.yysj.modules.portfolio.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yysj.modules.portfolio.dao.PortfolioImageDao;
import com.yysj.modules.portfolio.entity.PortfolioImage;
import com.yysj.modules.portfolio.service.PortfolioImageService;
import com.yysj.modules.upload.task.ImageProcessingTask;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 作品图片服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PortfolioImageServiceImpl implements PortfolioImageService {

    private final PortfolioImageDao portfolioImageDao;
    private final ImageProcessingTask imageProcessingTask;

    @Override
    @Transactional
    public void saveImage(Long portfolioId, String imageUrl) {
        // 查询当前最大sort值
        List<PortfolioImage> existing = portfolioImageDao.selectByPortfolioId(portfolioId);
        int maxSort = existing.stream()
                .mapToInt(PortfolioImage::getSort)
                .max()
                .orElse(-1);

        // 插入新记录
        PortfolioImage image = new PortfolioImage();
        image.setPortfolioId(portfolioId);
        image.setImageUrl(imageUrl);
        image.setSort(maxSort + 1);
        portfolioImageDao.insert(image);

        // 提交异步处理任务（生成缩略图）
        imageProcessingTask.submitForPortfolioImage(image.getId(), imageUrl);

        log.info("保存作品图片: portfolioId={}, imageId={}, imageUrl={}", portfolioId, image.getId(), imageUrl);
    }

    @Override
    @Transactional
    public void deleteImage(Long imageId) {
        PortfolioImage image = portfolioImageDao.selectById(imageId);
        if (image != null) {
            // 删除COS文件（骨架实现：暂无COS客户端）
            // 实际实现需调用COS客户端删除 image.getImageUrl()
            log.info("删除作品图片: imageId={}, imageUrl={}", imageId, image.getImageUrl());

            portfolioImageDao.deleteById(imageId);
        }
    }

    @Override
    @Transactional
    public void updateImageSort(List<Long> imageIds) {
        for (int i = 0; i < imageIds.size(); i++) {
            portfolioImageDao.update(null,
                    new LambdaUpdateWrapper<PortfolioImage>()
                            .eq(PortfolioImage::getId, imageIds.get(i))
                            .set(PortfolioImage::getSort, i)
            );
        }
        log.info("更新图片排序: imageIds={}", imageIds);
    }

    @Override
    public List<PortfolioImage> listByPortfolioId(Long portfolioId) {
        return portfolioImageDao.selectByPortfolioId(portfolioId);
    }
}
