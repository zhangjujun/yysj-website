package com.yysj.modules.contact.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yysj.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 联系留言实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_contact_message")
public class ContactMessage extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(type = IdType.AUTO)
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
    private java.time.LocalDateTime createTime;
}
