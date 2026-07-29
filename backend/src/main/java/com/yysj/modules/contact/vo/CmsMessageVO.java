package com.yysj.modules.contact.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * CMS留言列表展示VO
 */
@Data
public class CmsMessageVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 联系人姓名 */
    private String name;

    /** 联系邮箱 */
    private String email;

    /** 需求描述 */
    private String message;

    /** 是否已读: 0-未读, 1-已读 */
    private Integer isRead;

    /** 创建时间 */
    private LocalDateTime createTime;
}
