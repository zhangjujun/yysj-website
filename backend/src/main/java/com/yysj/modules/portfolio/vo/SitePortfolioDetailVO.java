package com.yysj.modules.portfolio.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 前台作品详情VO
 */
@Data
public class SitePortfolioDetailVO {

    private Long id;
    private String title;
    private String category;
    private String categoryLabel;
    private String coverImage;
    private String coverImageMedium;
    private String brief;
    private String description;
    private LocalDateTime publishTime;
    private Integer viewCount;
    private List<PortfolioImageVO> images;
    private NavigationVO prevWork;
    private NavigationVO nextWork;
    private List<RelatedWorkVO> relatedWorks;
}
