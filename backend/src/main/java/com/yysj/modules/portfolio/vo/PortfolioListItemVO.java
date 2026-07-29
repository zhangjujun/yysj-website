package com.yysj.modules.portfolio.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * CMS作品列表项VO
 */
@Data
public class PortfolioListItemVO {

    private Long id;
    private String title;
    private String category;
    private String categoryLabel;
    private String coverThumb;
    private Integer status;
    private String statusLabel;
    private Integer isFeatured;
    private Integer sort;
    private LocalDateTime publishTime;
    private LocalDateTime createTime;
}
