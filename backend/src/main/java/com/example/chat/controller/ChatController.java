package com.example.chat.controller;

import com.example.chat.dto.response.ApiResponse;
import com.example.chat.dto.response.MessageResponse;
import com.example.chat.entity.Message;
import com.example.chat.entity.User;
import com.example.chat.service.ChatService;
import com.example.chat.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/message")
@CrossOrigin(origins = "*")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private UserService userService;

    @GetMapping("/group")
    public ApiResponse<List<MessageResponse>> getGroupMessages() {
        List<Message> messages = chatService.getGroupMessages();
        List<MessageResponse> responses = messages.stream().map(this::toMessageResponse).collect(Collectors.toList());
        return ApiResponse.success(responses);
    }

    @GetMapping("/private/{userId}")
    public ApiResponse<List<MessageResponse>> getPrivateMessages(@PathVariable Integer userId, @RequestParam Integer targetUserId) {
        List<Message> messages = chatService.getPrivateMessages(userId, targetUserId);
        List<MessageResponse> responses = messages.stream().map(this::toMessageResponse).collect(Collectors.toList());
        return ApiResponse.success(responses);
    }

    private MessageResponse toMessageResponse(Message message) {
        MessageResponse response = new MessageResponse();
        response.setId(message.getId());
        response.setFromUserId(message.getFromUserId());
        response.setToUserId(message.getToUserId());
        response.setContent(message.getContent());
        response.setMessageType(message.getMessageType());
        response.setSendTime(message.getSendTime());
        
        User fromUser = userService.getUserById(message.getFromUserId());
        if (fromUser != null) {
            response.setFromUsername(fromUser.getUsername());
            response.setFromNickname(fromUser.getNickname());
        }
        
        return response;
    }
}
