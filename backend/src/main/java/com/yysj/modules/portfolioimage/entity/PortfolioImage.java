package com.yysj.modules.portfolioimage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 作品图片实体
 */
@Data
@TableName("t_portfolio_image")
public class PortfolioImage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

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
