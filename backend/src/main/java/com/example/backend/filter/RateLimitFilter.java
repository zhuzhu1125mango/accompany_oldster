package com.example.backend.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * API限流过滤器。
 * 基于IP地址进行限流，防止恶意请求和暴力攻击。
 * 
 * 【安全修复】限制单IP在时间窗口内的请求次数，保护登录等敏感接口。
 */
@Component
public class RateLimitFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitFilter.class);

    /**
     * 存储IP的请求计数：IP -> RequestCount
     */
    private final Map<String, RequestCount> requestCounts = new ConcurrentHashMap<>();

    /**
     * 时间窗口大小（秒）
     */
    @Value("${app.rate-limit.window-seconds:60}")
    private int windowSeconds;

    /**
     * 时间窗口内最大请求数
     */
    @Value("${app.rate-limit.max-requests:100}")
    private int maxRequests;

    /**
     * 登录接口特殊限流（更严格）
     */
    @Value("${app.rate-limit.login-max-requests:5}")
    private int loginMaxRequests;

    /**
     * 登录接口限流时间窗口（秒）
     */
    @Value("${app.rate-limit.login-window-seconds:60}")
    private int loginWindowSeconds;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String clientIp = getClientIp(httpRequest);
        String requestUri = httpRequest.getRequestURI();
        
        // 判断是否为登录请求
        boolean isLoginRequest = requestUri.contains("/auth/login");
        
        // 获取对应的限流配置
        int limit, window;
        if (isLoginRequest) {
            limit = loginMaxRequests;
            window = loginWindowSeconds;
        } else {
            limit = maxRequests;
            window = windowSeconds;
        }

        // 检查限流
        if (!tryAcquire(clientIp, limit, window)) {
            logger.warn("IP {} 触发限流，URI: {}", clientIp, requestUri);
            // 使用HTTP状态码429（请求过多），兼容不同版本的Servlet API
            httpResponse.setStatus(429);
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("{\"error\": \"请求过于频繁，请稍后再试\"}");
            return;
        }

        chain.doFilter(request, response);
    }

    /**
     * 尝试获取请求许可
     * @return true=允许请求，false=超过限流
     */
    private boolean tryAcquire(String ip, int maxRequests, int windowSeconds) {
        long currentWindow = System.currentTimeMillis() / (windowSeconds * 1000L);
        
        RequestCount count = requestCounts.compute(ip, (key, existing) -> {
            if (existing == null || existing.window != currentWindow) {
                return new RequestCount(currentWindow, 1);
            }
            return new RequestCount(currentWindow, existing.count.incrementAndGet());
        });

        return count.count.get() <= maxRequests;
    }

    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // 如果是多个代理，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip;
    }

    /**
     * 请求计数内部类
     */
    private static class RequestCount {
        final long window;
        final AtomicInteger count;

        RequestCount(long window, int count) {
            this.window = window;
            this.count = new AtomicInteger(count);
        }
    }
}