package com.example.bai7.configSecurity;

import com.example.bai7.entity.ChatMessage;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

@Component
public class MessageQueueManager {
    private final Map<String, BlockingQueue<ChatMessage>> messageQueues = new ConcurrentHashMap<>();

    public void addMessage(String receiver, ChatMessage message) {
        messageQueues.computeIfAbsent(receiver, key -> new LinkedBlockingQueue<>()).add(message);
    }

    public ChatMessage pollMessage(String receiver, long timeout, TimeUnit unit) throws InterruptedException {
        return messageQueues
                .computeIfAbsent(receiver, key -> new LinkedBlockingQueue<>())
                .poll(timeout, unit);
    }
}
