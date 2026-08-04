package com.yysj.modules.team.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yysj.modules.team.entity.TeamMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 团队成员Mapper
 */
@Mapper
public interface TeamMemberDao extends BaseMapper<TeamMember> {

    /**
     * 根据 name 精确查询数量（唯一性校验）
     */
    Long selectCountByName(@Param("name") String name);

    /**
     * 根据 name 查询数量，排除指定 ID（编辑时唯一性校验）
     */
    Long selectCountByNameExcludingId(@Param("name") String name, @Param("excludeId") Long excludeId);
}
