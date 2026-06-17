package com.example.chat.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Message {
    private Integer id;
    private Integer fromUserId;
    private Integer toUserId;
    private String content;
    private Integer messageType;
    private LocalDateTime sendTime;
}
