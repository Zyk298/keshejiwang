package com.guo.easychat.config;

import com.guo.easychat.interceptor.WebSocketChannelInterceptor;
import com.guo.easychat.interceptor.WebSocketHandshakeInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket 配置类
 * 配置 STOMP 协议和消息代理
 */
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final WebSocketHandshakeInterceptor handshakeInterceptor;
    private final WebSocketChannelInterceptor channelInterceptor;

    /**
     * 配置消息代理
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // 启用简单消息代理，用于向客户端发送消息
        // /topic 用于广播消息
        // /queue 用于点对点消息
        config.enableSimpleBroker("/topic", "/queue");

        // 设置应用程序目的地前缀
        // 客户端发送消息时需要加上此前缀
        config.setApplicationDestinationPrefixes("/app");

        // 设置用户目的地前缀
        config.setUserDestinationPrefix("/user");
    }

    /**
     * 注册 STOMP 端点
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // 注册 WebSocket 端点
        registry.addEndpoint("/ws")
                // 添加握手拦截器，用于 JWT 认证
                .addInterceptors(handshakeInterceptor)
                // 允许跨域
                .setAllowedOriginPatterns("*")
                // 启用 SockJS 支持（用于不支持 WebSocket 的浏览器）
                .withSockJS();
    }

    /**
     * 配置客户端入站通道拦截器
     */
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        // 添加通道拦截器，用于处理消息
        registration.interceptors(channelInterceptor);
    }
}
