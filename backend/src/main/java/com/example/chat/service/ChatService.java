package com.example.chat.service;

import com.example.chat.entity.Message;

import java.util.List;

public interface ChatService {
    void saveGroupMessage(Integer fromUserId, String content);
    
    void savePrivateMessage(Integer fromUserId, Integer toUserId, String content);
    
    List<Message> getGroupMessages();
    
    List<Message> getPrivateMessages(Integer userId1, Integer userId2);
}
