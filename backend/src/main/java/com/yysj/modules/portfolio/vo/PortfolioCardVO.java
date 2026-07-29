package com.yysj.modules.portfolio.vo;

import lombok.Data;

/**
 * 前台作品列表卡片VO
 */
@Data
public class PortfolioCardVO {

    private Long id;
    private String title;
    private String category;
    private String categoryLabel;
    private String coverThumb;
    private String coverMedium;
    private String brief;
}
