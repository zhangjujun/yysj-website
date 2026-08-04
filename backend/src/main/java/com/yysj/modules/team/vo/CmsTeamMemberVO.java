package com.yysj.modules.team.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * CMS团队成员列表/详情VO
 */
@Data
public class CmsTeamMemberVO {

    private Long id;

    /** 成员姓名 */
    private String name;

    /** 成员职位 */
    private String title;

    /** 头像URL */
    private String avatar;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
