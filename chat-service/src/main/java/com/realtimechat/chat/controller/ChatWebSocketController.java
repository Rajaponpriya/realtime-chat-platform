package com.realtimechat.chat.controller;

import com.realtimechat.chat.dto.CreateMessageRequest;
import com.realtimechat.chat.entity.Message;
import com.realtimechat.chat.service.MessageService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatWebSocketController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatWebSocketController(
            MessageService messageService,
            SimpMessagingTemplate messagingTemplate) {

        this.messageService = messageService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.send")
    public void sendMessage(CreateMessageRequest request) {

        Message message = messageService.createMessage(request);

        messagingTemplate.convertAndSend(
                "/topic/rooms/" + request.getRoomId(),
                message
        );
    }
}