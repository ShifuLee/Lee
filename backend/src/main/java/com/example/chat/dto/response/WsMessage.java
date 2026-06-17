package com.example.chat.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WsMessage {
    private String type;
    private Integer fromUserId;
    private String fromUsername;
    private String fromNickname;
    private Integer toUserId;
    private String content;
    private LocalDateTime sendTime;
    private Integer messageId;
}
