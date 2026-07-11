package com.platform.config;

import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class PriceWebSocketHandler extends TextWebSocketHandler {

    private final ConcurrentHashMap<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public PriceWebSocketHandler() {
        // 模拟价格推送
        scheduler.scheduleAtFixedRate(this::pushPrices, 0, 1, TimeUnit.SECONDS);
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String id = session.getId();
        sessions.put(id, session);
        System.out.println("WebSocket 连接建立: " + id + "，当前连接数: " + sessions.size());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session.getId());
        System.out.println("WebSocket 连接关闭: " + session.getId() + "，当前连接数: " + sessions.size());
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        // 处理客户端发来的消息（如订阅）
        System.out.println("收到消息: " + message.getPayload());
    }

    private void pushPrices() {
        if (sessions.isEmpty()) return;

        // 模拟价格数据
        String priceData = String.format(
                "{\"type\":\"price\",\"data\":{\"BTC\":%.2f,\"ETH\":%.2f,\"XRP\":%.4f,\"timestamp\":%d}}",
                65000 + Math.random() * 100 - 50,
                3500 + Math.random() * 20 - 10,
                0.60 + Math.random() * 0.02 - 0.01,
                System.currentTimeMillis()
        );

        TextMessage message = new TextMessage(priceData);

        for (WebSocketSession session : sessions.values()) {
            try {
                if (session.isOpen()) {
                    session.sendMessage(message);
                }
            } catch (Exception e) {
                // 忽略发送失败
            }
        }
    }
}