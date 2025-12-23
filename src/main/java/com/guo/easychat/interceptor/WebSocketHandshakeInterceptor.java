package com.guo.easychat.interceptor;

import com.guo.easychat.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * WebSocket 握手拦截器
 * 用于在 WebSocket 连接建立时进行 JWT 认证
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketHandshakeInterceptor implements HandshakeInterceptor {

    private final JwtUtil jwtUtil;

    /**
     * 握手前处理
     * 从请求参数中获取 JWT token 并验证
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) throws Exception {

        if (request instanceof ServletServerHttpRequest servletRequest) {
            // 从查询参数中获取 token
            String token = servletRequest.getServletRequest().getParameter("token");

            if (token == null || token.isEmpty()) {
                log.warn("WebSocket 握手失败: 缺少 token");
                return false;
            }

            try {
                // 验证 token
                if (!jwtUtil.validateToken(token)) {
                    log.warn("WebSocket 握手失败: token 无效或已过期");
                    return false;
                }

                // 从 token 中获取用户ID
                Long userId = jwtUtil.getUserIdFromToken(token);

                // 将用户ID存储到 WebSocket 会话属性中
                attributes.put("userId", userId);

                log.info("用户 {} 建立 WebSocket 连接", userId);
                return true;

            } catch (Exception e) {
                log.error("WebSocket 握手失败: token 解析错误", e);
                return false;
            }
        }

        return false;
    }

    /**
     * 握手后处理
     */
    @Override
    public void afterHandshake(ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {
        // 握手完成后的处理（如果需要）
    }
}
