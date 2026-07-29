package com.yysj.modules.partner.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * CMS合作伙伴详情VO
 */
@Data
public class CmsPartnerDetailVO {

    private Long id;

    /** 合作伙伴名称 */
    private String name;

    /** Logo URL */
    private String logoUrl;

    /** 官网链接 */
    private String website;

    /** 排序权重 */
    private Integer sort;

    /** 创建人 */
    private String createBy;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新人 */
    private String updateBy;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
