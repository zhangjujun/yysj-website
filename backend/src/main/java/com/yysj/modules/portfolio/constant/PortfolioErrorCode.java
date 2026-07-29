package com.yysj.modules.portfolio.constant;

/**
 * 作品模块错误码常量
 */
public final class PortfolioErrorCode {

    private PortfolioErrorCode() {}

    /** 作品名称已存在 */
    public static final int PORTFOLIO_TITLE_DUPLICATED = 20001;

    /** 作品不存在 */
    public static final int PORTFOLIO_NOT_FOUND = 40401;

    /** 请上传封面图 */
    public static final int COVER_IMAGE_REQUIRED = 40001;
}
