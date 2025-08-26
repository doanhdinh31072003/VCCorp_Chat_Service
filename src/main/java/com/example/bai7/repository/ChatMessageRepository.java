package com.example.bai7.repository;

import com.example.bai7.entity.ChatMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage,String> {
    @Query(value = "SELECT * FROM chat_message WHERE receiver =:username AND status = 'unread'", nativeQuery = true)
    List<ChatMessage> findUnreadMessageByReceiver(String username);
}
