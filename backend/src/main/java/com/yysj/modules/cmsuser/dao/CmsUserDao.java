package com.yysj.modules.cmsuser.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yysj.modules.cmsuser.entity.CmsUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * CMS用户Mapper
 */
@Mapper
public interface CmsUserDao extends BaseMapper<CmsUser> {
}
