package com.yysj.modules.portfolio.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yysj.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 作品图片实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_portfolio_image")
public class PortfolioImage extends BaseEntity {

    /** 关联作品ID */
    private Long portfolioId;

    /** 图片URL（原图） */
    private String imageUrl;

    /** 缩略图URL */
    private String imageThumb;

    /** 排序权重 */
    private Integer sort;

    /** 创建时间 */
    private LocalDateTime createTime;
}
