package com.yysj.modules.cmsuser.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yysj.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * CMS管理员用户实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_cms_user")
public class CmsUser extends BaseEntity {

    /** 用户名（登录账号） */
    private String username;

    /** 密码（BCrypt加密） */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 角色: cms_admin-超级管理员, cms_editor-内容编辑 */
    private String role;

    /** 连续登录失败次数 */
    private Integer loginFailCount;

    /** 账户锁定截止时间 */
    private LocalDateTime lockUntil;

    /** 逻辑删除: 0-正常, 1-已删除 */
    private Integer isDeleted;
}
