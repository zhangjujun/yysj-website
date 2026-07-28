package com.yysj.modules.portfolio.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yysj.modules.portfolio.entity.Portfolio;
import org.apache.ibatis.annotations.Mapper;

/**
 * 作品Mapper
 */
@Mapper
public interface PortfolioDao extends BaseMapper<Portfolio> {
}
