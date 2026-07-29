package com.yysj.modules.portfolio.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yysj.modules.portfolio.entity.PortfolioImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 作品图片Mapper
 */
@Mapper
public interface PortfolioImageDao extends BaseMapper<PortfolioImage> {

    /**
     * 按作品ID查询图片列表（按sort正序）
     */
    List<PortfolioImage> selectByPortfolioId(@Param("portfolioId") Long portfolioId);

    /**
     * 按作品ID物理删除图片
     */
    int deleteByPortfolioId(@Param("portfolioId") Long portfolioId);
}
