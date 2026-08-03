package com.yysj.modules.portfolio.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yysj.common.BusinessException;
import com.yysj.modules.portfolio.constant.PortfolioErrorCode;
import com.yysj.modules.portfolio.dao.PortfolioDao;
import com.yysj.modules.portfolio.dao.PortfolioImageDao;
import com.yysj.modules.portfolio.dto.PortfolioCreateDTO;
import com.yysj.modules.portfolio.dto.PortfolioUpdateDTO;
import com.yysj.modules.portfolio.entity.Portfolio;
import com.yysj.modules.portfolio.entity.PortfolioImage;
import com.yysj.modules.portfolio.enums.PortfolioStatus;
import com.yysj.modules.portfolio.service.PortfolioImageService;
import com.yysj.modules.portfolio.service.PortfolioService;
import com.yysj.modules.portfolio.vo.*;
import com.yysj.modules.upload.task.ImageProcessingTask;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 作品服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PortfolioServiceImpl implements PortfolioService {

    private final PortfolioDao portfolioDao;
    private final PortfolioImageDao portfolioImageDao;
    private final PortfolioImageService portfolioImageService;
    private final ImageProcessingTask imageProcessingTask;

    // ========== CMS接口实现 ==========

    @Override
    @Transactional
    public Portfolio create(PortfolioCreateDTO dto, Long creatorId) {
        // title唯一性校验
        long count = portfolioDao.selectCount(
                new LambdaQueryWrapper<Portfolio>()
                        .eq(Portfolio::getTitle, dto.getTitle())
                        .eq(Portfolio::getIsDeleted, 0)
        );
        if (count > 0) {
            throw new BusinessException(PortfolioErrorCode.PORTFOLIO_TITLE_DUPLICATED, "作品名称已存在");
        }

        Portfolio portfolio = new Portfolio();
        portfolio.setTitle(dto.getTitle());
        portfolio.setCategory(dto.getCategory());
        portfolio.setCoverImage(dto.getCoverImage() != null ? dto.getCoverImage() : "");
        portfolio.setBrief(dto.getBrief());
        portfolio.setDescription(dto.getDescription());
        portfolio.setSort(dto.getSort() != null ? dto.getSort() : 0);
        portfolio.setStatus(PortfolioStatus.DRAFT.getValue());
        portfolio.setCreator(creatorId);

        portfolioDao.insert(portfolio);

        // 如果有封面图，提交异步处理任务
        if (StringUtils.hasText(dto.getCoverImage())) {
            imageProcessingTask.submit(portfolio.getId(), dto.getCoverImage());
        }

        log.info("创建作品: id={}, title={}, creatorId={}", portfolio.getId(), portfolio.getTitle(), creatorId);
        return portfolio;
    }

    @Override
    @Transactional
    public void update(Long id, PortfolioUpdateDTO dto) {
        Portfolio existing = portfolioDao.selectById(id);
        if (existing == null || existing.getIsDeleted() == 1) {
            throw new BusinessException(PortfolioErrorCode.PORTFOLIO_NOT_FOUND, "作品不存在");
        }

        // title唯一性校验（排除自身）
        long count = portfolioDao.selectCount(
                new LambdaQueryWrapper<Portfolio>()
                        .eq(Portfolio::getTitle, dto.getTitle())
                        .ne(Portfolio::getId, id)
                        .eq(Portfolio::getIsDeleted, 0)
        );
        if (count > 0) {
            throw new BusinessException(PortfolioErrorCode.PORTFOLIO_TITLE_DUPLICATED, "作品名称已存在");
        }

        portfolioDao.update(null,
                new LambdaUpdateWrapper<Portfolio>()
                        .eq(Portfolio::getId, id)
                        .set(Portfolio::getTitle, dto.getTitle())
                        .set(Portfolio::getCategory, dto.getCategory())
                        .set(Portfolio::getCoverImage, dto.getCoverImage() != null ? dto.getCoverImage() : "")
                        .set(Portfolio::getBrief, dto.getBrief())
                        .set(Portfolio::getDescription, dto.getDescription())
                        .set(dto.getSort() != null, Portfolio::getSort, dto.getSort())
                        .set(dto.getStatus() != null, Portfolio::getStatus, dto.getStatus())
        );

        // 如果封面图变更，提交异步处理任务
        if (StringUtils.hasText(dto.getCoverImage()) && !dto.getCoverImage().equals(existing.getCoverImage())) {
            imageProcessingTask.submit(id, dto.getCoverImage());
        }

        log.info("更新作品: id={}", id);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Portfolio portfolio = portfolioDao.selectById(id);
        if (portfolio == null || portfolio.getIsDeleted() == 1) {
            throw new BusinessException(PortfolioErrorCode.PORTFOLIO_NOT_FOUND, "作品不存在");
        }

        // 删除COS文件（骨架实现）
        log.info("删除作品COS文件: id={}, coverImage={}", id, portfolio.getCoverImage());

        // 逻辑删除作品
        portfolioDao.deleteById(id);

        // 删除详情图片（COS文件 + 数据库记录）
        portfolioImageService.listByPortfolioId(id).forEach(img -> {
            portfolioImageService.deleteImage(img.getId());
        });

        log.info("删除作品: id={}", id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status, Long operatorId) {
        Portfolio portfolio = portfolioDao.selectById(id);
        if (portfolio == null || portfolio.getIsDeleted() == 1) {
            throw new BusinessException(PortfolioErrorCode.PORTFOLIO_NOT_FOUND, "作品不存在");
        }

        if (status == PortfolioStatus.PUBLISHED.getValue()) {
            // 发布：校验封面图
            if (!StringUtils.hasText(portfolio.getCoverImage())) {
                throw new BusinessException(PortfolioErrorCode.COVER_IMAGE_REQUIRED, "请上传封面图");
            }
            // 首次发布时写入publishTime
            if (portfolio.getPublishTime() == null) {
                portfolioDao.update(null,
                        new LambdaUpdateWrapper<Portfolio>()
                                .eq(Portfolio::getId, id)
                                .set(Portfolio::getStatus, PortfolioStatus.PUBLISHED.getValue())
                                .set(Portfolio::getPublishTime, LocalDateTime.now())
                                .set(Portfolio::getUpdater, operatorId)
                );
            } else {
                portfolioDao.update(null,
                        new LambdaUpdateWrapper<Portfolio>()
                                .eq(Portfolio::getId, id)
                                .set(Portfolio::getStatus, PortfolioStatus.PUBLISHED.getValue())
                                .set(Portfolio::getUpdater, operatorId)
                );
            }
            log.info("发布作品: id={}, operatorId={}", id, operatorId);
        } else {
            // 下架：publishTime保持不变
            portfolioDao.update(null,
                    new LambdaUpdateWrapper<Portfolio>()
                            .eq(Portfolio::getId, id)
                            .set(Portfolio::getStatus, PortfolioStatus.DRAFT.getValue())
                            .set(Portfolio::getUpdater, operatorId)
            );
            log.info("下架作品: id={}, operatorId={}", id, operatorId);
        }
    }

    @Override
    @Transactional
    public void updateFeatured(Long id, Integer isFeatured) {
        Portfolio portfolio = portfolioDao.selectById(id);
        if (portfolio == null || portfolio.getIsDeleted() == 1) {
            throw new BusinessException(PortfolioErrorCode.PORTFOLIO_NOT_FOUND, "作品不存在");
        }
        portfolioDao.update(null,
                new LambdaUpdateWrapper<Portfolio>()
                        .eq(Portfolio::getId, id)
                        .set(Portfolio::getIsFeatured, isFeatured)
        );
        log.info("更新精选状态: id={}, isFeatured={}", id, isFeatured);
    }

    @Override
    @Transactional
    public void updateSort(Long id, Integer sort) {
        portfolioDao.update(null,
                new LambdaUpdateWrapper<Portfolio>()
                        .eq(Portfolio::getId, id)
                        .set(Portfolio::getSort, sort)
        );
        log.info("更新排序权重: id={}, sort={}", id, sort);
    }

    @Override
    public CmsPortfolioDetailVO detail(Long id) {
        Portfolio portfolio = portfolioDao.selectById(id);
        if (portfolio == null || portfolio.getIsDeleted() == 1) {
            throw new BusinessException(PortfolioErrorCode.PORTFOLIO_NOT_FOUND, "作品不存在");
        }

        CmsPortfolioDetailVO vo = new CmsPortfolioDetailVO();
        vo.setId(portfolio.getId());
        vo.setTitle(portfolio.getTitle());
        vo.setCategory(portfolio.getCategory());
        vo.setCoverImage(portfolio.getCoverImage());
        vo.setCoverImageThumb(portfolio.getCoverImageThumb());
        vo.setCoverImageMedium(portfolio.getCoverImageMedium());
        vo.setBrief(portfolio.getBrief());
        vo.setDescription(portfolio.getDescription());
        vo.setStatus(portfolio.getStatus());
        vo.setIsFeatured(portfolio.getIsFeatured());
        vo.setSort(portfolio.getSort());
        vo.setPublishTime(portfolio.getPublishTime());
        vo.setCreator(portfolio.getCreator());
        vo.setCreateTime(portfolio.getCreateTime());
        vo.setUpdater(portfolio.getUpdater());
        vo.setUpdateTime(portfolio.getUpdateTime());

        // 查询详情图片
        List<PortfolioImage> images = portfolioImageService.listByPortfolioId(id);
        vo.setImages(images.stream().map(this::toImageVO).collect(Collectors.toList()));

        return vo;
    }

    @Override
    public Page<PortfolioListItemVO> page(Integer pageNum, Integer pageSize, String category, Integer status, String keyword) {
        Page<Portfolio> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Portfolio> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Portfolio::getIsDeleted, 0);
        if (StringUtils.hasText(category)) {
            wrapper.eq(Portfolio::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(Portfolio::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Portfolio::getTitle, keyword);
        }
        wrapper.orderByDesc(Portfolio::getSort).orderByDesc(Portfolio::getPublishTime);

        Page<Portfolio> result = portfolioDao.selectPage(page, wrapper);

        Page<PortfolioListItemVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toListItemVO).collect(Collectors.toList()));
        return voPage;
    }

    // ========== Site(前台)接口实现 ==========

    @Override
    public Page<PortfolioCardVO> sitePage(String category, Integer pageNum, Integer pageSize) {
        int size = Math.min(pageSize != null ? pageSize : 12, 24);
        Page<Portfolio> page = new Page<>(pageNum != null ? pageNum : 1, size);

        LambdaQueryWrapper<Portfolio> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Portfolio::getIsDeleted, 0);
        wrapper.eq(Portfolio::getStatus, PortfolioStatus.PUBLISHED.getValue());
        if (StringUtils.hasText(category)) {
            wrapper.eq(Portfolio::getCategory, category);
        }
        wrapper.orderByDesc(Portfolio::getSort).orderByDesc(Portfolio::getPublishTime);

        Page<Portfolio> result = portfolioDao.selectPage(page, wrapper);

        Page<PortfolioCardVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toCardVO).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public SitePortfolioDetailVO siteDetail(Long id) {
        Portfolio portfolio = portfolioDao.selectById(id);
        if (portfolio == null || portfolio.getIsDeleted() == 1 || !portfolio.getStatus().equals(PortfolioStatus.PUBLISHED.getValue())) {
            throw new BusinessException(PortfolioErrorCode.PORTFOLIO_NOT_FOUND, "作品不存在或已下架/已删除");
        }

        SitePortfolioDetailVO vo = new SitePortfolioDetailVO();
        vo.setId(portfolio.getId());
        vo.setTitle(portfolio.getTitle());
        vo.setCategory(portfolio.getCategory());
        vo.setCategoryLabel(getCategoryLabel(portfolio.getCategory()));
        vo.setCoverImage(portfolio.getCoverImage());
        vo.setCoverImageMedium(portfolio.getCoverImageMedium());
        vo.setBrief(portfolio.getBrief());
        vo.setDescription(portfolio.getDescription());
        vo.setPublishTime(portfolio.getPublishTime());
        vo.setViewCount(portfolio.getViewCount());

        // 查询详情图片
        List<PortfolioImage> images = portfolioImageService.listByPortfolioId(id);
        vo.setImages(images.stream().map(this::toImageVO).collect(Collectors.toList()));

        // prevWork/nextWork（按sort+publishTime邻近）
        Portfolio prevWork = findPrevWork(id, portfolio.getSort(), portfolio.getPublishTime());
        Portfolio nextWork = findNextWork(id, portfolio.getSort(), portfolio.getPublishTime());
        vo.setPrevWork(toNavigationVO(prevWork, "已是最早"));
        vo.setNextWork(toNavigationVO(nextWork, "已是最晚"));

        // relatedWorks（同分类已发布作品3条）
        List<Portfolio> related = portfolioDao.selectList(
                new LambdaQueryWrapper<Portfolio>()
                        .eq(Portfolio::getCategory, portfolio.getCategory())
                        .eq(Portfolio::getStatus, PortfolioStatus.PUBLISHED.getValue())
                        .ne(Portfolio::getId, id)
                        .orderByDesc(Portfolio::getSort)
                        .last("LIMIT 3")
        );
        vo.setRelatedWorks(related.stream().map(this::toRelatedVO).collect(Collectors.toList()));

        // 异步更新浏览次数，不阻塞主线程
        final Long portfolioId = id;
        CompletableFuture.runAsync(() -> {
            try {
                portfolioDao.updateViewCount(portfolioId);
            } catch (Exception e) {
                log.warn("更新浏览次数失败: portfolioId={}", portfolioId, e);
            }
        });

        return vo;
    }

    @Override
    public List<PortfolioCardVO> siteFeaturedWorks() {
        List<Portfolio> list = portfolioDao.selectList(
                new LambdaQueryWrapper<Portfolio>()
                        .eq(Portfolio::getIsDeleted, 0)
                        .eq(Portfolio::getIsFeatured, 1)
                        .eq(Portfolio::getStatus, PortfolioStatus.PUBLISHED.getValue())
                        .orderByDesc(Portfolio::getSort)
                        .orderByDesc(Portfolio::getCreateTime)
                        .last("LIMIT 9")
        );
        return list.stream().map(this::toCardVO).collect(Collectors.toList());
    }

    // ========== 私有辅助方法 ==========

    private String getCategoryLabel(String category) {
        if ("album".equals(category)) {
            return "画册设计";
        } else if ("rollup".equals(category)) {
            return "易拉宝设计";
        }
        return category;
    }

    private String getStatusLabel(Integer status) {
        if (status == null) return "";
        return status == 1 ? "已发布" : "草稿";
    }

    private PortfolioListItemVO toListItemVO(Portfolio p) {
        PortfolioListItemVO vo = new PortfolioListItemVO();
        vo.setId(p.getId());
        vo.setTitle(p.getTitle());
        vo.setCategory(p.getCategory());
        vo.setCategoryLabel(getCategoryLabel(p.getCategory()));
        vo.setCoverThumb(p.getCoverImageThumb());
        vo.setStatus(p.getStatus());
        vo.setStatusLabel(getStatusLabel(p.getStatus()));
        vo.setIsFeatured(p.getIsFeatured());
        vo.setSort(p.getSort());
        vo.setPublishTime(p.getPublishTime());
        vo.setCreateTime(p.getCreateTime());
        return vo;
    }

    private PortfolioCardVO toCardVO(Portfolio p) {
        PortfolioCardVO vo = new PortfolioCardVO();
        vo.setId(p.getId());
        vo.setTitle(p.getTitle());
        vo.setCategory(p.getCategory());
        vo.setCategoryLabel(getCategoryLabel(p.getCategory()));
        vo.setCoverThumb(p.getCoverImageThumb());
        vo.setCoverMedium(p.getCoverImageMedium());
        vo.setBrief(p.getBrief());
        return vo;
    }

    private PortfolioImageVO toImageVO(PortfolioImage img) {
        PortfolioImageVO vo = new PortfolioImageVO();
        vo.setId(img.getId());
        vo.setImageUrl(img.getImageUrl());
        vo.setImageThumb(img.getImageThumb());
        vo.setSort(img.getSort());
        return vo;
    }

    private RelatedWorkVO toRelatedVO(Portfolio p) {
        RelatedWorkVO vo = new RelatedWorkVO();
        vo.setId(p.getId());
        vo.setTitle(p.getTitle());
        vo.setCoverThumb(p.getCoverImageThumb());
        return vo;
    }

    private NavigationVO toNavigationVO(Portfolio p, String defaultTitle) {
        NavigationVO vo = new NavigationVO();
        if (p != null) {
            vo.setId(p.getId());
            vo.setTitle(p.getTitle());
        } else {
            vo.setId(0L);
            vo.setTitle(defaultTitle);
        }
        return vo;
    }

    private Portfolio findPrevWork(Long currentId, Integer sort, LocalDateTime publishTime) {
        // 查找sort更小或sort相同但publishTime更早的作品
        List<Portfolio> list = portfolioDao.selectList(
                new LambdaQueryWrapper<Portfolio>()
                        .eq(Portfolio::getIsDeleted, 0)
                        .eq(Portfolio::getStatus, PortfolioStatus.PUBLISHED.getValue())
                        .and(w -> w.lt(Portfolio::getSort, sort)
                                .or().eq(Portfolio::getSort, sort).lt(Portfolio::getPublishTime, publishTime))
                        .orderByDesc(Portfolio::getSort)
                        .orderByAsc(Portfolio::getPublishTime)
                        .last("LIMIT 1")
        );
        return list.isEmpty() ? null : list.get(0);
    }

    private Portfolio findNextWork(Long currentId, Integer sort, LocalDateTime publishTime) {
        // 查找sort更大或sort相同但publishTime更晚的作品
        List<Portfolio> list = portfolioDao.selectList(
                new LambdaQueryWrapper<Portfolio>()
                        .eq(Portfolio::getIsDeleted, 0)
                        .eq(Portfolio::getStatus, PortfolioStatus.PUBLISHED.getValue())
                        .and(w -> w.gt(Portfolio::getSort, sort)
                                .or().eq(Portfolio::getSort, sort).gt(Portfolio::getPublishTime, publishTime))
                        .orderByAsc(Portfolio::getSort)
                        .orderByDesc(Portfolio::getPublishTime)
                        .last("LIMIT 1")
        );
        return list.isEmpty() ? null : list.get(0);
    }
}
