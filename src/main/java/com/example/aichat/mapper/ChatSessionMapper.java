package com.example.aichat.mapper;

import com.example.aichat.domain.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChatSessionMapper {

    int insert(ChatSession session);

    ChatSession findById(@Param("id") Long id);

    List<ChatSession> findByUserId(@Param("userId") Long userId);

    int touchUpdatedAt(@Param("id") Long id);

    void updateTitle(@Param("id") Long id, @Param("title") String title);

    void deleteById(@Param("id") Long id);
}
