package com.yysj.modules.company.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yysj.modules.company.entity.CompanyInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 公司信息Mapper
 */
@Mapper
public interface CompanyInfoDao extends BaseMapper<CompanyInfo> {
}
