package com.yysj.modules.team.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yysj.common.BusinessException;
import com.yysj.modules.team.dao.TeamMemberDao;
import com.yysj.modules.team.dto.TeamMemberCreateDTO;
import com.yysj.modules.team.dto.TeamMemberUpdateDTO;
import com.yysj.modules.team.entity.TeamMember;
import com.yysj.modules.team.service.ITeamMemberService;
import com.yysj.modules.team.vo.CmsTeamMemberVO;
import com.yysj.modules.team.vo.SiteTeamMemberVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 团队成员服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeamMemberServiceImpl implements ITeamMemberService {

    private static final int ERR_NAME_DUPLICATED = 16003;
    private static final int ERR_NOT_FOUND = 16004;

    private final TeamMemberDao teamMemberDao;

    @Override
    public Page<CmsTeamMemberVO> pageMembers(String name, Integer pageNum, Integer pageSize) {
        Page<TeamMember> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<TeamMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TeamMember::getIsDeleted, 0);
        if (StringUtils.hasText(name)) {
            wrapper.like(TeamMember::getName, name);
        }
        wrapper.orderByDesc(TeamMember::getCreateTime);

        Page<TeamMember> result = teamMemberDao.selectPage(page, wrapper);

        Page<CmsTeamMemberVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toCmsVO).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public CmsTeamMemberVO getMemberDetail(Long id) {
        TeamMember member = teamMemberDao.selectById(id);
        if (member == null || member.getIsDeleted() == 1) {
            throw new BusinessException(ERR_NOT_FOUND, "团队成员不存在");
        }
        return toCmsVO(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CmsTeamMemberVO createMember(TeamMemberCreateDTO dto, String operatorUsername) {
        // 校验姓名唯一性
        if (teamMemberDao.selectCountByName(dto.getName()) > 0) {
            throw new BusinessException(ERR_NAME_DUPLICATED, "该姓名已存在");
        }

        TeamMember member = new TeamMember();
        member.setName(dto.getName());
        member.setTitle(dto.getTitle());
        member.setAvatar(dto.getAvatar());
        teamMemberDao.insert(member);

        log.info("CMS新建团队成员: id={}, name={}, operator={}", member.getId(), member.getName(), operatorUsername);
        return toCmsVO(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CmsTeamMemberVO updateMember(Long id, TeamMemberUpdateDTO dto, String operatorUsername) {
        TeamMember member = teamMemberDao.selectById(id);
        if (member == null || member.getIsDeleted() == 1) {
            throw new BusinessException(ERR_NOT_FOUND, "团队成员不存在");
        }

        // 校验姓名唯一性（排除自身）
        if (teamMemberDao.selectCountByNameExcludingId(dto.getName(), id) > 0) {
            throw new BusinessException(ERR_NAME_DUPLICATED, "该姓名已存在");
        }

        member.setName(dto.getName());
        member.setTitle(dto.getTitle());
        member.setAvatar(dto.getAvatar());
        teamMemberDao.updateById(member);

        log.info("CMS更新团队成员: id={}, operator={}", id, operatorUsername);
        return toCmsVO(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMember(Long id) {
        TeamMember member = teamMemberDao.selectById(id);
        if (member == null || member.getIsDeleted() == 1) {
            throw new BusinessException(ERR_NOT_FOUND, "团队成员不存在");
        }
        teamMemberDao.deleteById(id);
        log.info("CMS删除团队成员: id={}", id);
    }

    @Override
    public List<SiteTeamMemberVO> listSiteMembers() {
        LambdaQueryWrapper<TeamMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TeamMember::getIsDeleted, 0)
               .orderByDesc(TeamMember::getCreateTime);
        return teamMemberDao.selectList(wrapper)
                .stream()
                .map(this::toSiteVO)
                .collect(Collectors.toList());
    }

    private CmsTeamMemberVO toCmsVO(TeamMember m) {
        CmsTeamMemberVO vo = new CmsTeamMemberVO();
        vo.setId(m.getId());
        vo.setName(m.getName());
        vo.setTitle(m.getTitle());
        vo.setAvatar(m.getAvatar());
        vo.setCreateTime(m.getCreateTime());
        vo.setUpdateTime(m.getUpdateTime());
        return vo;
    }

    private SiteTeamMemberVO toSiteVO(TeamMember m) {
        SiteTeamMemberVO vo = new SiteTeamMemberVO();
        vo.setName(m.getName());
        vo.setTitle(m.getTitle());
        vo.setAvatar(m.getAvatar());
        return vo;
    }
}