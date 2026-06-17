package com.example.chat.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageResponse {
    private Integer id;
    private Integer fromUserId;
    private String fromUsername;
    private String fromNickname;
    private Integer toUserId;
    private String content;
    private Integer messageType;
    private LocalDateTime sendTime;
}
