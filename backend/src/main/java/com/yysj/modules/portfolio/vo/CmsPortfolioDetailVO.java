package com.yysj.modules.portfolio.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * CMS作品详情VO
 */
@Data
public class CmsPortfolioDetailVO {

    private Long id;
    private String title;
    private String category;
    private String coverImage;
    private String coverImageThumb;
    private String coverImageMedium;
    private String brief;
    private String description;
    private Integer status;
    private Integer isFeatured;
    private Integer sort;
    private LocalDateTime publishTime;
    private List<PortfolioImageVO> images;
    private Long creator;
    private LocalDateTime createTime;
    private Long updater;
    private LocalDateTime updateTime;
}
