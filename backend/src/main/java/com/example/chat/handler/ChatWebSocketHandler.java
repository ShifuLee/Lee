package com.example.chat.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.example.chat.dto.response.WsMessage;
import com.example.chat.entity.User;
import com.example.chat.service.ChatService;
import com.example.chat.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private static final Map<Integer, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    @Autowired
    private UserService userService;

    @Autowired
    private ChatService chatService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Integer userId = (Integer) session.getAttributes().get("userId");
        if (userId != null) {
            userSessions.put(userId, session);
            userService.updateOnlineStatus(userId, 1);
            broadcastOnlineUsers();
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        JSONObject jsonMessage = JSON.parseObject(payload);
        
        Integer userId = (Integer) session.getAttributes().get("userId");
        if (userId == null) {
            userId = jsonMessage.getInteger("userId");
            if (userId != null) {
                session.getAttributes().put("userId", userId);
                userSessions.put(userId, session);
                userService.updateOnlineStatus(userId, 1);
                broadcastOnlineUsers();
            }
        }
        
        String type = jsonMessage.getString("type");
        
        if ("group".equals(type)) {
            handleGroupMessage(userId, jsonMessage);
        } else if ("private".equals(type)) {
            handlePrivateMessage(userId, jsonMessage);
        } else if ("logout".equals(type)) {
            handleLogout(userId);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Integer userId = (Integer) session.getAttributes().get("userId");
        if (userId != null) {
            userSessions.remove(userId);
            userService.updateOnlineStatus(userId, 0);
            broadcastOnlineUsers();
        }
    }

    private void handleGroupMessage(Integer userId, JSONObject jsonMessage) throws Exception {
        String content = jsonMessage.getString("content");
        if (content == null || content.trim().isEmpty()) {
            return;
        }
        
        chatService.saveGroupMessage(userId, content);
        
        User fromUser = userService.getUserById(userId);
        WsMessage wsMessage = new WsMessage();
        wsMessage.setType("group");
        wsMessage.setFromUserId(userId);
        wsMessage.setFromUsername(fromUser.getUsername());
        wsMessage.setFromNickname(fromUser.getNickname());
        wsMessage.setContent(content);
        wsMessage.setSendTime(LocalDateTime.now());
        
        broadcastMessage(wsMessage);
    }

    private void handlePrivateMessage(Integer userId, JSONObject jsonMessage) throws Exception {
        Integer toUserId = jsonMessage.getInteger("toUserId");
        String content = jsonMessage.getString("content");
        
        if (toUserId == null || content == null || content.trim().isEmpty()) {
            return;
        }
        
        chatService.savePrivateMessage(userId, toUserId, content);
        
        User fromUser = userService.getUserById(userId);
        WsMessage wsMessage = new WsMessage();
        wsMessage.setType("private");
        wsMessage.setFromUserId(userId);
        wsMessage.setFromUsername(fromUser.getUsername());
        wsMessage.setFromNickname(fromUser.getNickname());
        wsMessage.setToUserId(toUserId);
        wsMessage.setContent(content);
        wsMessage.setSendTime(LocalDateTime.now());
        
        sendToUser(toUserId, wsMessage);
        sendToUser(userId, wsMessage);
    }

    private void handleLogout(Integer userId) {
        userSessions.remove(userId);
        userService.updateOnlineStatus(userId, 0);
        try {
            broadcastOnlineUsers();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void broadcastMessage(WsMessage message) throws Exception {
        String json = JSON.toJSONString(message);
        for (WebSocketSession session : userSessions.values()) {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(json));
            }
        }
    }

    private void sendToUser(Integer userId, WsMessage message) throws Exception {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            String json = JSON.toJSONString(message);
            session.sendMessage(new TextMessage(json));
        }
    }

    private void broadcastOnlineUsers() throws Exception {
        List<User> onlineUsers = userService.getAllOnlineUsers();
        WsMessage wsMessage = new WsMessage();
        wsMessage.setType("online_list");
        wsMessage.setContent(JSON.toJSONString(onlineUsers));
        
        broadcastMessage(wsMessage);
    }
}
