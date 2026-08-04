package com.yysj.modules.team.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yysj.modules.team.dto.TeamMemberCreateDTO;
import com.yysj.modules.team.dto.TeamMemberUpdateDTO;
import com.yysj.modules.team.vo.CmsTeamMemberVO;
import com.yysj.modules.team.vo.SiteTeamMemberVO;

import java.util.List;

/**
 * 团队成员服务接口
 */
public interface ITeamMemberService {

    /**
     * 分页查询团队成员列表（CMS）
     */
    Page<CmsTeamMemberVO> pageMembers(String name, Integer pageNum, Integer pageSize);

    /**
     * 获取团队成员详情
     */
    CmsTeamMemberVO getMemberDetail(Long id);

    /**
     * 新增团队成员
     */
    CmsTeamMemberVO createMember(TeamMemberCreateDTO dto, String operatorUsername);

    /**
     * 编辑团队成员
     */
    CmsTeamMemberVO updateMember(Long id, TeamMemberUpdateDTO dto, String operatorUsername);

    /**
     * 删除团队成员
     */
    void deleteMember(Long id);

    /**
     * 获取前台展示用团队成员列表（不分页，按创建时间倒序）
     */
    List<SiteTeamMemberVO> listSiteMembers();
}