package com.yysj.modules.team.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yysj.common.Result;
import com.yysj.config.JwtConfig;
import com.yysj.modules.cmsuser.service.CmsUserService;
import com.yysj.modules.team.dto.TeamMemberCreateDTO;
import com.yysj.modules.team.dto.TeamMemberUpdateDTO;
import com.yysj.modules.team.service.ITeamMemberService;
import com.yysj.modules.team.vo.CmsTeamMemberVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * CMS团队成员管理接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/cms/team-members")
@RequiredArgsConstructor
public class CmsTeamMemberController {

    private final ITeamMemberService teamMemberService;
    private final JwtConfig jwtConfig;
    private final CmsUserService cmsUserService;

    /**
     * 团队成员列表（分页 + 搜索）
     */
    @GetMapping
    public Result<Page<CmsTeamMemberVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name
    ) {
        Page<CmsTeamMemberVO> page = teamMemberService.pageMembers(name, pageNum, pageSize);
        return Result.ok(page);
    }

    /**
     * 团队成员详情
     */
    @GetMapping("/{id}")
    public Result<CmsTeamMemberVO> detail(@PathVariable Long id) {
        return Result.ok(teamMemberService.getMemberDetail(id));
    }

    /**
     * 新建团队成员
     */
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_CMS_EDITOR', 'ROLE_CMS_ADMIN')")
    public Result<CmsTeamMemberVO> create(@Valid @RequestBody TeamMemberCreateDTO dto) {
        String username = getCurrentUsername();
        CmsTeamMemberVO result = teamMemberService.createMember(dto, username);
        log.info("CMS_OPER: 新建团队成员, name={}, operator={}", dto.getName(), username);
        return Result.ok(result);
    }

    /**
     * 编辑团队成员
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_CMS_EDITOR', 'ROLE_CMS_ADMIN')")
    public Result<CmsTeamMemberVO> update(@PathVariable Long id,
                                          @Valid @RequestBody TeamMemberUpdateDTO dto) {
        String username = getCurrentUsername();
        CmsTeamMemberVO result = teamMemberService.updateMember(id, dto, username);
        log.info("CMS_OPER: 编辑团队成员, id={}, operator={}", id, username);
        return Result.ok(result);
    }

    /**
     * 删除团队成员（仅CMS_ADMIN可操作）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_CMS_ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        String username = getCurrentUsername();
        teamMemberService.deleteMember(id);
        log.info("CMS_OPER: 删除团队成员, id={}, operator={}", id, username);
        return Result.ok(null);
    }

    /**
     * 从JWT获取当前用户名
     */
    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getCredentials() != null) {
            String token = auth.getCredentials().toString();
            return jwtConfig.getUsernameFromToken(token);
        }
        return null;
    }
}
