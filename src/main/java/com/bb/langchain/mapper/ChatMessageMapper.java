package com.bb.langchain.mapper;

import com.bb.langchain.domain.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChatMessageMapper {

    void insert(ChatMessage message);

    List<ChatMessage> listByConversationId(@Param("conversationId") Long conversationId);
}


