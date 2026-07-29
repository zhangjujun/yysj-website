package com.yysj.modules.portfolio.vo;

import lombok.Data;

/**
 * 首页精选作品VO
 */
@Data
public class PortfolioHomeFeaturedVO {

    private Long id;
    private String title;
    private String category;
    private String categoryLabel;
    private String coverThumb;
    private String coverMedium;
    private String brief;
}
