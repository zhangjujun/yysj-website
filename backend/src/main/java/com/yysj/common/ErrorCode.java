package com.yysj.common;

/**
 * 统一错误码常量类
 */
public final class ErrorCode {

    private ErrorCode() {}

    // 通用错误 1xxxx
    /** 参数校验失败 */
    public static final int PARAM_VALID_ERROR = 10001;
    /** 未认证 */
    public static final int UNAUTHORIZED = 10002;
    /** 无权限 */
    public static final int FORBIDDEN = 10003;

    // 认证模块 2xxxx
    /** 用户名或密码错误 */
    public static final int AUTH_FAIL = 20001;
    /** 账户已锁定 */
    public static final int ACCOUNT_LOCKED = 20002;
    /** Token无效或已过期 */
    public static final int TOKEN_INVALID = 20003;

    // 上传模块 4xxxx
    /** 不支持的图片格式 */
    public static final int UNSUPPORTED_IMAGE_FORMAT = 40001;
    /** 图片大小超限 */
    public static final int IMAGE_SIZE_EXCEEDED = 40002;
    /** 不支持的媒体类型 */
    public static final int UNSUPPORTED_MEDIA_TYPE = 40003;

    // 业务异常由具体模块定义
}
