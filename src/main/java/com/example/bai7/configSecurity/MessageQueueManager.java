package com.example.bai7.configSecurity;

import com.example.bai7.entity.ChatMessage;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

//Queue trong bộ nhớ để phục vụ tin nhắn real-time khi online.
@Component
public class MessageQueueManager {
    private final Map<String, BlockingQueue<ChatMessage>> messageQueues = new ConcurrentHashMap<>();
/*
Kiểm tra xem trong messageQueues đã có hàng đợi cho người nhận chưa.
Nếu chưa có → tạo new LinkedBlockingQueue<>().
Thêm message vào hàng đợi.
 */
    public void addMessage(String receiver, ChatMessage message) {
        messageQueues.computeIfAbsent(receiver, key -> new LinkedBlockingQueue<>()).add(message);
    }

/*
Dùng khi người nhận online và đang đợi tin nhắn (ví dụ long polling hoặc WebSocket).
Lấy tin nhắn từ hàng đợi với timeout (nếu hết thời gian mà chưa có tin nhắn thì trả về null).
BlockingQueue chứa danh sách tin nhắn chờ xử lý cho từng user.
Mỗi khi user gửi tin nhắn, nó được thêm vào queue của người nhận (addMessage).
Khi user online, server sẽ lấy tin nhắn từ queue ra bằng pollMessage.
 */
public List<ChatMessage> pollMessages(String receiver, long timeout, TimeUnit unit) throws InterruptedException {
    BlockingQueue<ChatMessage> queue =
            messageQueues.computeIfAbsent(receiver, key -> new LinkedBlockingQueue<>());

    List<ChatMessage> messages = new ArrayList<>();
    // Lấy ít nhất 1 tin trong thời gian timeout
    ChatMessage first = queue.poll(timeout, unit);
    if (first != null) {
        messages.add(first);
        // Sau khi lấy được 1 tin thì vét hết số còn lại
        queue.drainTo(messages);
    }
    return messages;
}

}
