package com.yysj.modules.team.vo;

import lombok.Data;

/**
 * 前台团队成员公开VO
 */
@Data
public class SiteTeamMemberVO {

    /** 成员姓名 */
    private String name;

    /** 成员职位 */
    private String title;

    /** 头像URL */
    private String avatar;
}
