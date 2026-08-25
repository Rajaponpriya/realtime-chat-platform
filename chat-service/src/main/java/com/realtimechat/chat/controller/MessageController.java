package com.realtimechat.chat.controller;

import com.realtimechat.chat.dto.CreateMessageRequest;
import com.realtimechat.chat.dto.UpdateMessageStatusRequest;
import com.realtimechat.chat.entity.Message;
import com.realtimechat.chat.service.MessageService;
import jakarta.validation.Valid;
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
            @Valid @RequestBody CreateMessageRequest request) {

        return ResponseEntity.ok(
                messageService.createMessage(request)
        );
    }

    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<Message>> getMessagesByRoom(
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {

        return ResponseEntity.ok(
                messageService.getMessagesByRoom(roomId, page, size)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Message> updateMessageStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMessageStatusRequest request) {

        return ResponseEntity.ok(
                messageService.updateMessageStatus(id, request.getStatus())
        );
    }
}
