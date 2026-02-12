package com.bb.langchain.domain;

import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class ChatMessage {

    private Long id;

    /**
     * 会话 id，用于把一轮轮消息串起来
     */
    private Long conversationId;

    /**
     * 角色：user / assistant / system
     */
    private String role;

    /**
     * 消息内容
     */
    private String content;

    private OffsetDateTime createdAt;
}


