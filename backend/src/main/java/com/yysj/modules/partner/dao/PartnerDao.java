package com.yysj.modules.partner.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yysj.modules.partner.entity.Partner;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 合作伙伴Mapper
 */
@Mapper
public interface PartnerDao extends BaseMapper<Partner> {

    /**
     * 前台列表：已删除过滤 + sort DESC + createTime DESC
     */
    List<Partner> selectSiteList();

    /**
     * CMS列表：已删除过滤 + name 模糊搜索 + sort DESC
     */
    List<Partner> selectCmsList(@Param("name") String name);

    /**
     * 根据 name 精确查询数量（唯一性校验）
     */
    Long selectCountByName(@Param("name") String name);

    /**
     * 根据 name 查询数量，排除指定 ID（编辑时唯一性校验）
     */
    Long selectCountByNameExcludingId(@Param("name") String name, @Param("excludeId") Long excludeId);
}
