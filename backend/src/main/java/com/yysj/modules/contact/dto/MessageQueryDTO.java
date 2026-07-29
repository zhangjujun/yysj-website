package com.yysj.modules.contact.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * CMS留言列表查询DTO
 */
@Data
public class MessageQueryDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 页码 */
    @Min(value = 1, message = "页码最小为1")
    private Integer pageNum = 1;

    /** 每页条数 */
    @Min(value = 1, message = "每页条数最小为1")
    @Max(value = 100, message = "每页条数最大为100")
    private Integer pageSize = 10;

    /** 姓名关键词搜索 */
    private String name;

    /** 邮箱关键词搜索 */
    private String email;

    /** 已读状态筛选: 0-未读, 1-已读, null-全部 */
    private Integer isRead;
}
