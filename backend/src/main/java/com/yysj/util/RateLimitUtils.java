package com.yysj.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * IP频率限制工具
 * 基于ConcurrentHashMap实现，60秒窗口内最多3次
 */
public final class RateLimitUtils {

    private RateLimitUtils() {}

    /** 窗口时间（秒） */
    private static final long WINDOW_SECONDS = 60;

    /** 窗口内最大请求次数 */
    private static final int MAX_REQUESTS = 3;

    /** IP访问记录 */
    private static final ConcurrentHashMap<String, IpRecord> IP_RECORD_MAP = new ConcurrentHashMap<>();

    /** 清理过期记录调度器 */
    private static final ScheduledExecutorService CLEANUP_EXECUTOR = Executors.newSingleThreadScheduledExecutor();

    static {
        // 每分钟清理一次过期记录
        CLEANUP_EXECUTOR.scheduleAtFixedRate(
                RateLimitUtils::cleanupExpiredRecords,
                1, 1, TimeUnit.MINUTES
        );
    }

    /**
     * 检查IP是否超过频率限制
     * @param ip IP地址
     * @return true=超过限制, false=未超过限制
     */
    public static boolean isRateLimited(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }

        long now = System.currentTimeMillis();
        IpRecord record = IP_RECORD_MAP.computeIfAbsent(ip, k -> new IpRecord());

        synchronized (record) {
            // 清理窗口外的旧记录
            record.cleanupOldRecords(now);

            // 检查是否超过限制
            if (record.count >= MAX_REQUESTS) {
                return true;
            }

            // 记录本次访问
            record.timestamps.put(now, true);
            record.count++;
            return false;
        }
    }

    /**
     * 获取IP在当前窗口内的剩余尝试次数
     * @param ip IP地址
     * @return 剩余尝试次数
     */
    public static int getRemainingAttempts(String ip) {
        if (ip == null || ip.isEmpty()) {
            return MAX_REQUESTS;
        }

        IpRecord record = IP_RECORD_MAP.get(ip);
        if (record == null) {
            return MAX_REQUESTS;
        }

        synchronized (record) {
            record.cleanupOldRecords(System.currentTimeMillis());
            return Math.max(0, MAX_REQUESTS - record.count);
        }
    }

    /**
     * 清理过期的IP记录
     */
    private static void cleanupExpiredRecords() {
        long expireTime = System.currentTimeMillis() - TimeUnit.SECONDS.toMillis(WINDOW_SECONDS * 2);
        IP_RECORD_MAP.entrySet().removeIf(entry -> {
            synchronized (entry.getValue()) {
                entry.getValue().cleanupOldRecords(System.currentTimeMillis());
                return entry.getValue().isEmpty();
            }
        });
    }

    /**
     * IP访问记录
     */
    private static class IpRecord {
        /** 访问时间戳列表 */
        private final ConcurrentHashMap<Long, Boolean> timestamps = new ConcurrentHashMap<>();
        /** 当前窗口内访问次数 */
        private volatile int count = 0;

        boolean isEmpty() {
            return count == 0 && timestamps.isEmpty();
        }

        void cleanupOldRecords(long now) {
            long expireTime = now - TimeUnit.SECONDS.toMillis(WINDOW_SECONDS);
            timestamps.entrySet().removeIf(entry -> {
                if (entry.getKey() < expireTime) {
                    count = Math.max(0, count - 1);
                    return true;
                }
                return false;
            });
        }
    }
}
