package com.example.chat.mapper;

import com.example.chat.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MessageMapper {
    int insert(Message message);
    
    List<Message> selectGroupMessages();
    
    List<Message> selectPrivateMessages(@Param("userId1") Integer userId1, @Param("userId2") Integer userId2);
}
