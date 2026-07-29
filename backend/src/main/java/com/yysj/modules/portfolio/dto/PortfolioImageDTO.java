package com.yysj.modules.portfolio.dto;

import lombok.Data;

/**
 * 作品图片DTO（用于接口返回）
 */
@Data
public class PortfolioImageDTO {

    private Long id;
    private Long portfolioId;
    private String imageUrl;
    private String imageThumb;
    private Integer sort;
}
