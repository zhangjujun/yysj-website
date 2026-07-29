package com.yysj.modules.upload.task;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yysj.modules.portfolio.dao.PortfolioDao;
import com.yysj.modules.portfolio.dao.PortfolioImageDao;
import com.yysj.modules.portfolio.entity.Portfolio;
import com.yysj.modules.portfolio.entity.PortfolioImage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.Executor;

/**
 * 图片处理异步任务
 * 下载原图 → 生成缩略图(400×300) → 生成中图(800×600) → WebP转换 → 上传COS → 更新Portfolio字段
 *
 * Trigger机制: 由FEAT-002业务接口调用submit()入队
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ImageProcessingTask {

    private final PortfolioDao portfolioDao;
    private final PortfolioImageDao portfolioImageDao;
    @Qualifier("imageProcessingExecutor")
    private final Executor imageProcessingExecutor;

    /** 缩略图尺寸 */
    private static final int THUMB_WIDTH = 400;
    private static final int THUMB_HEIGHT = 300;

    /** 中图尺寸 */
    private static final int MEDIUM_WIDTH = 800;
    private static final int MEDIUM_HEIGHT = 600;

    /** 图片质量 */
    private static final float QUALITY = 0.85f;

    /**
     * 提交图片处理任务
     * @param portfolioId 作品ID
     * @param imageUrl 原图URL
     */
    public void submit(Long portfolioId, String imageUrl) {
        imageProcessingExecutor.execute(() -> process(portfolioId, imageUrl));
    }

    /**
     * 提交详情图片处理任务
     * @param imageId 作品图片ID
     * @param imageUrl 原图URL
     */
    public void submitForPortfolioImage(Long imageId, String imageUrl) {
        imageProcessingExecutor.execute(() -> processPortfolioImage(imageId, imageUrl));
    }

    /**
     * 处理图片
     */
    private void process(Long portfolioId, String imageUrl) {
        log.info("开始处理图片: portfolioId={}, imageUrl={}", portfolioId, imageUrl);

        try {
            // 1. 下载原图
            byte[] originalBytes = downloadImage(imageUrl);
            if (originalBytes == null) {
                log.error("图片下载失败: imageUrl={}", imageUrl);
                return;
            }

            // 2. 生成缩略图
            byte[] thumbBytes = generateThumbnail(originalBytes, THUMB_WIDTH, THUMB_HEIGHT);
            String thumbUrl = uploadToCos(thumbBytes, portfolioId, "thumb.webp");

            // 3. 生成中图
            byte[] mediumBytes = generateThumbnail(originalBytes, MEDIUM_WIDTH, MEDIUM_HEIGHT);
            String mediumUrl = uploadToCos(mediumBytes, portfolioId, "medium.webp");

            // 4. 更新Portfolio记录
            updatePortfolioImages(portfolioId, thumbUrl, mediumUrl);

            log.info("图片处理完成: portfolioId={}, thumbUrl={}, mediumUrl={}", portfolioId, thumbUrl, mediumUrl);

        } catch (Exception e) {
            log.error("图片处理异常: portfolioId={}, error={}", portfolioId, e.getMessage(), e);
            // 图片处理失败仅记录日志，不重试
        }
    }

    /**
     * 处理详情图片
     */
    private void processPortfolioImage(Long imageId, String imageUrl) {
        log.info("开始处理详情图片: imageId={}, imageUrl={}", imageId, imageUrl);

        try {
            // 1. 下载原图
            byte[] originalBytes = downloadImage(imageUrl);
            if (originalBytes == null) {
                log.error("详情图片下载失败: imageUrl={}", imageUrl);
                return;
            }

            // 2. 生成缩略图
            byte[] thumbBytes = generateThumbnail(originalBytes, THUMB_WIDTH, THUMB_HEIGHT);
            String thumbUrl = uploadToCosForImage(thumbBytes, imageId, "thumb.webp");

            // 3. 更新PortfolioImage记录
            portfolioImageDao.update(null,
                    new LambdaUpdateWrapper<PortfolioImage>()
                            .eq(PortfolioImage::getId, imageId)
                            .set(PortfolioImage::getImageThumb, thumbUrl)
            );

            log.info("详情图片处理完成: imageId={}, thumbUrl={}", imageId, thumbUrl);

        } catch (Exception e) {
            log.error("详情图片处理异常: imageId={}, error={}", imageId, e.getMessage(), e);
        }
    }

    /**
     * 上传详情图片缩略图到COS
     */
    private String uploadToCosForImage(byte[] data, Long imageId, String suffix) {
        // 骨架实现 - 返回模拟URL
        return String.format("https://assets.yysj.com/portfolio/images/%d_%s", imageId, suffix);
    }

    /**
     * 下载图片
     */
    private byte[] downloadImage(String imageUrl) {
        try (InputStream in = new URL(imageUrl).openStream();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            return out.toByteArray();
        } catch (Exception e) {
            log.error("图片下载失败: url={}, error={}", imageUrl, e.getMessage());
            return null;
        }
    }

    /**
     * 生成缩略图并转换为WebP
     */
    private byte[] generateThumbnail(byte[] original, int width, int height) {
        try (InputStream in = new ByteArrayInputStream(original);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Thumbnails.of(in)
                    .size(width, height)
                    .outputQuality(QUALITY)
                    .outputFormat("webp")
                    .toOutputStream(out);
            return out.toByteArray();
        } catch (Exception e) {
            log.error("缩略图生成失败: width={}, height={}, error={}", width, height, e.getMessage());
            return original; // 降级：返回原图
        }
    }

    /**
     * 上传到COS
     * 注意：此处为骨架实现，实际调用腾讯云COS SDK
     */
    private String uploadToCos(byte[] data, Long portfolioId, String suffix) {
        // 骨架实现 - 返回模拟URL
        // 实际实现需要使用腾讯云COS SDK上传
        return String.format("https://assets.yysj.com/portfolio/%d_%s", portfolioId, suffix);
    }

    /**
     * 更新Portfolio记录
     */
    private void updatePortfolioImages(Long portfolioId, String thumbUrl, String mediumUrl) {
        portfolioDao.update(null,
                new LambdaUpdateWrapper<Portfolio>()
                        .eq(Portfolio::getId, portfolioId)
                        .set(Portfolio::getCoverImageThumb, thumbUrl)
                        .set(Portfolio::getCoverImageMedium, mediumUrl)
        );
    }
}
