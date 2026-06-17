package com.example.chat.service;

import com.example.chat.entity.User;

import java.util.List;

public interface UserService {
    User login(String username, String password);
    
    User register(String username, String password, String nickname);
    
    void logout(Integer userId);
    
    void updateOnlineStatus(Integer userId, Integer status);
    
    List<User> getAllOnlineUsers();
    
    User getUserById(Integer userId);
}
