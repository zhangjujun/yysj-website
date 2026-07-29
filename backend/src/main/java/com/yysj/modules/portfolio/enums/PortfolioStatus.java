package com.yysj.modules.portfolio.enums;

/**
 * 作品状态枚举
 */
public enum PortfolioStatus {

    /** 草稿 */
    DRAFT(0, "草稿"),

    /** 已发布 */
    PUBLISHED(1, "已发布");

    private final int value;
    private final String label;

    PortfolioStatus(int value, String label) {
        this.value = value;
        this.label = label;
    }

    public int getValue() {
        return value;
    }

    public String getLabel() {
        return label;
    }

    public static PortfolioStatus fromValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (PortfolioStatus status : values()) {
            if (status.value == value) {
                return status;
            }
        }
        return null;
    }

    /**
     * 是否可以发布
     */
    public boolean canPublish() {
        return this == DRAFT;
    }

    /**
     * 是否可以下架
     */
    public boolean canOffline() {
        return this == PUBLISHED;
    }
}
