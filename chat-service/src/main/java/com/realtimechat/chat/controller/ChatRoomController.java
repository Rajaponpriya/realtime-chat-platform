package com.realtimechat.chat.controller;

import com.realtimechat.chat.dto.CreateRoomRequest;
import com.realtimechat.chat.entity.ChatRoom;
import com.realtimechat.chat.service.ChatRoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class ChatRoomController {

    private final ChatRoomService chatRoomService;

    public ChatRoomController(ChatRoomService chatRoomService) {
        this.chatRoomService = chatRoomService;
    }

    @GetMapping
    public ResponseEntity<List<ChatRoom>> getAllRooms() {
        return ResponseEntity.ok(chatRoomService.getAllRooms());
    }

    @PostMapping
    public ResponseEntity<ChatRoom> createRoom(@Valid @RequestBody CreateRoomRequest request) {
        ChatRoom createdRoom = chatRoomService.createRoom(request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRoom);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChatRoom> getRoomById(@PathVariable Long id) {
        ChatRoom room = chatRoomService.getRoomById(id);
        return ResponseEntity.ok(room);
    }
}
