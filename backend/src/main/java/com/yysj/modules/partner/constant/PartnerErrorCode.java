package com.yysj.modules.partner.constant;

/**
 * 合作伙伴错误码常量
 * 错误码分段：3xxxx 为 Partner 模块
 */
public final class PartnerErrorCode {

    private PartnerErrorCode() {}

    /** 合作伙伴名称已存在 */
    public static final int PARTNER_NAME_DUPLICATED = 30001;

    /** 合作伙伴不存在 */
    public static final int PARTNER_NOT_FOUND = 30002;

    /** logoUrl 不能为空 */
    public static final int PARTNER_LOGO_URL_REQUIRED = 30003;

    /** website 格式不正确 */
    public static final int PARTNER_WEBSITE_ILLEGAL_FORMAT = 30004;
}
