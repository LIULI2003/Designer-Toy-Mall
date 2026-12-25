package com.toymall.config;

import com.toymall.common.JwtUtil;
import com.toymall.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {
    
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        
        String token = request.getHeader("Authorization");
        
        if (token == null || !token.startsWith("Bearer ")) {
            // AI 接口允许匿名访问：没有 token 时直接放行，userId 保持为空
            if (isOptionalAuth(request.getRequestURI())) {
                return true;
            }
            sendUnauthorized(response, "No token provided");
            return false;
        }
        
        token = token.substring(7);
        
        try {
            if (jwtUtil.isTokenExpired(token)) {
                sendUnauthorized(response, "Token expired");
                return false;
            }
            
            if (jwtUtil.isAdminToken(token)) {
                Long adminId = jwtUtil.getAdminId(token);
                request.setAttribute("adminId", adminId);
            } else if (jwtUtil.isSellerToken(token)) {
                Long sellerUserId = jwtUtil.getSellerUserId(token);
                Long sellerId = jwtUtil.getSellerId(token);
                request.setAttribute("sellerUserId", sellerUserId);
                request.setAttribute("sellerId", sellerId);
                request.setAttribute("userId", sellerUserId);
                String username = jwtUtil.getUsername(token);
                request.setAttribute("username", username);
            } else {
                Long userId = jwtUtil.getUserId(token);
                String username = jwtUtil.getUsername(token);
                request.setAttribute("userId", userId);
                request.setAttribute("username", username);
            }
            
            return true;
        } catch (Exception e) {
            sendUnauthorized(response, "Invalid token");
            return false;
        }
    }
    
    /** 可选登录的接口：带 token 时解析出 userId，不带 token 也允许访问 */
    private boolean isOptionalAuth(String uri) {
        if (uri == null) return false;
        return uri.startsWith("/api/ai/recommend");
    }

    private void sendUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        Result<?> result = Result.error(401, message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
