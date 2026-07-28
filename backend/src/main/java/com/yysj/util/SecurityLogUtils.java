package com.yysj.util;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

/**
 * 安全日志工具
 * 记录登录成功/失败、频率限制触发、JWT校验失败等安全事件到INFO级别
 */
@Slf4j
public final class SecurityLogUtils {

    private SecurityLogUtils() {}

    /**
     * 记录登录成功
     */
    public static void logLoginSuccess(String username, String role, String clientIp) {
        log.info("CMS登录成功: username={}, role={}, ip={}", username, role, clientIp);
    }

    /**
     * 记录登录失败
     */
    public static void logLoginFail(String username, String reason, String clientIp) {
        log.info("CMS登录失败-{}: username={}, ip={}", reason, username, clientIp);
    }

    /**
     * 记录JWT校验失败
     */
    public static void logJwtFail(String reason, String clientIp) {
        log.info("JWT校验失败: reason={}, ip={}", reason, clientIp);
    }

    /**
     * 记录频率限制触发
     */
    public static void logRateLimitTrigger(String clientIp) {
        log.info("频率限制触发: ip={}", clientIp);
    }

    /**
     * 记录XSS拦截
     */
    public static void logXssBlock(String field, String clientIp) {
        log.info("XSS拦截: field={}, ip={}", field, clientIp);
    }
}
