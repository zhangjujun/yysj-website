package com.yysj.modules.team.controller;

import com.yysj.common.Result;
import com.yysj.modules.team.service.ITeamMemberService;
import com.yysj.modules.team.vo.SiteTeamMemberVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前台团队成员公开接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/site/team-members")
@RequiredArgsConstructor
public class SiteTeamMemberController {

    private final ITeamMemberService teamMemberService;

    /**
     * 获取团队成员列表（公开，无需认证）
     * 返回 is_deleted=0 的记录，按 createTime DESC 排序
     */
    @GetMapping
    public Result<List<SiteTeamMemberVO>> list() {
        return Result.ok(teamMemberService.listSiteMembers());
    }
}
