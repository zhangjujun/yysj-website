package com.yysj.modules.partner.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yysj.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 合作伙伴实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_partner")
public class Partner extends BaseEntity {

    /** 合作伙伴名称 */
    private String name;

    /** Logo URL */
    private String logoUrl;

    /** 官网链接 */
    private String website;

    /** 排序权重（值越大越靠前） */
    private Integer sort;

    /** 创建人 */
    private String createBy;

    /** 更新人 */
    private String updateBy;
}
