package com.example.chat.dto.response;

import lombok.Data;

@Data
public class UserResponse {
    private Integer id;
    private String username;
    private String nickname;
    private String avatar;
    private Integer onlineStatus;
}
