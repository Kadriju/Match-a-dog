package com.matchme.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // The browser connects here. The handshake is a normal HTTP request, so it goes
        // through SecurityConfig and needs the same JWT cookie as the REST API.
        registry.addEndpoint("/ws")
                .setAllowedOrigins("http://localhost:3000");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Messages for one user go to /user/queue/..., and Spring delivers them
        // only to that user's own connections.
        registry.enableSimpleBroker("/queue");
        registry.setUserDestinationPrefix("/user");
        registry.setApplicationDestinationPrefixes("/app");
    }

     @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        // Checks every message that comes in from a browser: what it may subscribe to
        // and what it may send to.
        registration.interceptors(new WebSocketAccessInterceptor());
    }
}