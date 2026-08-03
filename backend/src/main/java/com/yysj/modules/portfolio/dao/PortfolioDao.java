package com.yysj.modules.portfolio.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yysj.modules.portfolio.entity.Portfolio;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 作品Mapper
 */
@Mapper
public interface PortfolioDao extends BaseMapper<Portfolio> {

    /**
     * 浏览次数 +1
     */
    void updateViewCount(@Param("id") Long id);
}
