package com.example.chat.service.impl;

import com.example.chat.entity.Message;
import com.example.chat.mapper.MessageMapper;
import com.example.chat.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private MessageMapper messageMapper;

    @Override
    public void saveGroupMessage(Integer fromUserId, String content) {
        Message message = new Message();
        message.setFromUserId(fromUserId);
        message.setToUserId(null);
        message.setContent(content);
        message.setMessageType(1);
        message.setSendTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    @Override
    public void savePrivateMessage(Integer fromUserId, Integer toUserId, String content) {
        Message message = new Message();
        message.setFromUserId(fromUserId);
        message.setToUserId(toUserId);
        message.setContent(content);
        message.setMessageType(2);
        message.setSendTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    @Override
    public List<Message> getGroupMessages() {
        return messageMapper.selectGroupMessages();
    }

    @Override
    public List<Message> getPrivateMessages(Integer userId1, Integer userId2) {
        return messageMapper.selectPrivateMessages(userId1, userId2);
    }
}
