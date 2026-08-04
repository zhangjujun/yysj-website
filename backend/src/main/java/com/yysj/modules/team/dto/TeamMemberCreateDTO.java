package com.yysj.modules.team.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增团队成员请求DTO
 */
@Data
public class TeamMemberCreateDTO {

    /** 成员姓名 */
    @NotBlank(message = "姓名不能为空")
    @Size(max = 20, message = "姓名不能超过20字符")
    private String name;

    /** 成员职位 */
    @NotBlank(message = "职位不能为空")
    @Size(max = 50, message = "职位不能超过50字符")
    private String title;

    /** 头像URL */
    private String avatar;
}
