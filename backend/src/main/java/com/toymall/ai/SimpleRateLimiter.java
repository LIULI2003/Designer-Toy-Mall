package com.toymall.ai;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 轻量级内存限流器（固定窗口）。
 * <p>
 * 用于给匿名可访问的 AI 接口（如 /api/ai/chat）加一道按调用方维度的频控，
 * 防止无鉴权接口被刷爆外部大模型额度或打挂服务。单机场景足够；多实例部署时建议换成 Redis 计数。
 */
@Component
public class SimpleRateLimiter {

    /** 每个 key 一个计数窗口 */
    private static final class Window {
        final long start;
        final AtomicInteger count = new AtomicInteger(0);

        Window(long start) {
            this.start = start;
        }
    }

    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private final AtomicLong ops = new AtomicLong(0);

    /**
     * @param key      调用方标识（如客户端 IP + 接口名）
     * @param limit    窗口内允许的最大次数
     * @param windowMs 窗口时长（毫秒）
     * @return true 表示放行，false 表示已超限
     */
    public boolean allow(String key, int limit, long windowMs) {
        long now = System.currentTimeMillis();
        Window w = windows.compute(key, (k, cur) -> {
            if (cur == null || now - cur.start >= windowMs) {
                return new Window(now);
            }
            return cur;
        });
        boolean allowed = w.count.incrementAndGet() <= limit;

        // 周期性清理过期窗口，避免不同来源 IP 导致 map 无限增长
        if (ops.incrementAndGet() % 1000 == 0) {
            long cleanupNow = System.currentTimeMillis();
            windows.entrySet().removeIf(e -> cleanupNow - e.getValue().start >= windowMs * 2);
        }
        return allowed;
    }
}
