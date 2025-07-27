package com.example.bai7.configSecurity;

import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
@Component
@EnableWebSocketMessageBroker
public class WebsocketConfig  implements WebSocketMessageBrokerConfigurer {
    @Override
   public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*").withSockJS();
      // dam bao tin nhan tu client den server dung thu tu
        registry.setPreserveReceiveOrder(true);
        registry.addEndpoint("/ws-native") //  native WebSocket client (BE dùng cái này)
                .setAllowedOriginPatterns("*");
    }
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes("/app");
        registry.enableSimpleBroker("/topic","/user");
        //đăt prefix cho các tin nhắn được gửi bằng phương thức convertandsenduser
        registry.setUserDestinationPrefix("/user");
        registry.setPreservePublishOrder(true);
    }

}
