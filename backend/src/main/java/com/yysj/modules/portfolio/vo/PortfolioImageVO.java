package com.yysj.modules.portfolio.vo;

import lombok.Data;

/**
 * 作品图片VO
 */
@Data
public class PortfolioImageVO {

    private Long id;
    private String imageUrl;
    private String imageThumb;
    private Integer sort;
}
