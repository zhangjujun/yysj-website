package com.yysj.modules.team.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yysj.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 团队成员实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_team_member")
public class TeamMember extends BaseEntity {

    /** 成员姓名 */
    private String name;

    /** 成员职位 */
    private String title;

    /** 头像URL */
    private String avatar;
}
