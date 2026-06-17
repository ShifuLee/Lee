package com.example.chat.service.impl;

import com.example.chat.entity.User;
import com.example.chat.mapper.UserMapper;
import com.example.chat.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            user.setLastLoginTime(LocalDateTime.now());
            user.setOnlineStatus(1);
            userMapper.update(user);
            return user;
        }
        return null;
    }

    @Override
    public User register(String username, String password, String nickname) {
        if (userMapper.selectByUsername(username) != null) {
            return null;
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setOnlineStatus(0);
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return userMapper.selectByUsername(username);
    }

    @Override
    public void logout(Integer userId) {
        userMapper.updateOnlineStatus(userId, 0);
    }

    @Override
    public void updateOnlineStatus(Integer userId, Integer status) {
        userMapper.updateOnlineStatus(userId, status);
    }

    @Override
    public List<User> getAllOnlineUsers() {
        return userMapper.selectAllOnlineUsers();
    }

    @Override
    public User getUserById(Integer userId) {
        return userMapper.selectById(userId);
    }
}
