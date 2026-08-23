package com.realtimechat.chat.controller;

import com.realtimechat.chat.dto.CreateMessageRequest;
import com.realtimechat.chat.entity.Message;
import com.realtimechat.chat.service.MessageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public ResponseEntity<Message> createMessage(
            @RequestBody CreateMessageRequest request) {

        return ResponseEntity.ok(
                messageService.createMessage(request)
        );
    }

    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<Message>> getMessagesByRoom(
            @PathVariable Long roomId) {

        return ResponseEntity.ok(
                messageService.getMessagesByRoom(roomId)
        );
    }
}