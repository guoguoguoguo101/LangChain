package com.bb.langchain.controller;

import com.bb.langchain.service.ChatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * 简单的 SSE 流式接口：
     * 请求体：{ "conversationId": 123, "message": "你好" }
     * 返回：text/event-stream
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestBody Map<String, Object> body) {
        Long conversationId = body.get("conversationId") == null
                ? null
                : Long.valueOf(body.get("conversationId").toString());
        String message = body.get("message") == null ? "" : body.get("message").toString();

        SseEmitter emitter = new SseEmitter(0L);

        // 真正流式：LLM 逐 token 回调，我们逐 token 通过 SSE 推给前端
        new Thread(() -> chatService.chatStream(
                conversationId,
                message,
                token -> {
                    try {
                        emitter.send(SseEmitter.event().name("chunk").data(token));
                    } catch (IOException e) {
                        emitter.completeWithError(e);
                    }
                },
                () -> {
                    try {
                        emitter.send(SseEmitter.event().name("end").data("[DONE]"));
                        emitter.complete();
                    } catch (IOException e) {
                        emitter.completeWithError(e);
                    }
                },
                error -> emitter.completeWithError(error)
        )).start();

        return emitter;
    }
}


