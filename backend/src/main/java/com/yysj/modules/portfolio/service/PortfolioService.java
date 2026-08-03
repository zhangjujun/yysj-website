package com.yysj.modules.portfolio.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yysj.modules.portfolio.dto.PortfolioCreateDTO;
import com.yysj.modules.portfolio.dto.PortfolioUpdateDTO;
import com.yysj.modules.portfolio.entity.Portfolio;
import com.yysj.modules.portfolio.vo.*;
import java.util.List;

/**
 * 作品服务接口
 */
public interface PortfolioService {

    /**
     * 创建作品
     */
    Portfolio create(PortfolioCreateDTO dto, Long creatorId);

    /**
     * 更新作品
     */
    void update(Long id, PortfolioUpdateDTO dto);

    /**
     * 删除作品
     */
    void delete(Long id);

    /**
     * 更新状态（发布/下架）
     */
    void updateStatus(Long id, Integer status, Long operatorId);

    /**
     * 更新精选状态
     */
    void updateFeatured(Long id, Integer isFeatured);

    /**
     * 更新排序权重
     */
    void updateSort(Long id, Integer sort);

    /**
     * 作品详情
     */
    CmsPortfolioDetailVO detail(Long id);

    /**
     * CMS分页查询
     */
    Page<PortfolioListItemVO> page(Integer pageNum, Integer pageSize, String category, Integer status, String keyword);

    // ========== Site (前台) ==========

    /**
     * 前台作品列表
     */
    Page<PortfolioCardVO> sitePage(String category, Integer pageNum, Integer pageSize);

    /**
     * 前台作品详情
     */
    SitePortfolioDetailVO siteDetail(Long id);

    /**
     * 首页精选作品
     */
    List<PortfolioCardVO> siteFeaturedWorks();
}
