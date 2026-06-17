package com.example.chat.mapper;

import com.example.chat.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    User selectByUsername(@Param("username") String username);
    
    User selectById(@Param("id") Integer id);
    
    int insert(User user);
    
    int update(User user);
    
    int updateOnlineStatus(@Param("id") Integer id, @Param("onlineStatus") Integer onlineStatus);
    
    List<User> selectAllOnlineUsers();
}
