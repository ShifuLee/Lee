package com.example.chat.controller;

import com.example.chat.dto.request.LoginRequest;
import com.example.chat.dto.request.RegisterRequest;
import com.example.chat.dto.response.ApiResponse;
import com.example.chat.dto.response.UserResponse;
import com.example.chat.entity.User;
import com.example.chat.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ApiResponse<UserResponse> login(@RequestBody LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return ApiResponse.error(400, "用户名不能为空");
        }
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return ApiResponse.error(400, "密码不能为空");
        }
        
        User user = userService.login(request.getUsername(), request.getPassword());
        if (user != null) {
            return ApiResponse.success(toUserResponse(user));
        }
        return ApiResponse.error(401, "用户名或密码错误");
    }

    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@RequestBody RegisterRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return ApiResponse.error(400, "用户名不能为空");
        }
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return ApiResponse.error(400, "密码不能为空");
        }
        if (request.getNickname() == null || request.getNickname().trim().isEmpty()) {
            return ApiResponse.error(400, "昵称不能为空");
        }
        
        User user = userService.register(request.getUsername(), request.getPassword(), request.getNickname());
        if (user != null) {
            return ApiResponse.success("注册成功", toUserResponse(user));
        }
        return ApiResponse.error(400, "用户名已存在");
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestParam Integer userId) {
        userService.logout(userId);
        return ApiResponse.success(null);
    }

    @GetMapping("/online")
    public ApiResponse<List<UserResponse>> getOnlineUsers() {
        List<User> users = userService.getAllOnlineUsers();
        List<UserResponse> responses = users.stream().map(this::toUserResponse).collect(Collectors.toList());
        return ApiResponse.success(responses);
    }

    @GetMapping("/info")
    public ApiResponse<UserResponse> getUserInfo(@RequestParam Integer userId) {
        User user = userService.getUserById(userId);
        if (user != null) {
            return ApiResponse.success(toUserResponse(user));
        }
        return ApiResponse.error(404, "用户不存在");
    }

    private UserResponse toUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setOnlineStatus(user.getOnlineStatus());
        return response;
    }
}
