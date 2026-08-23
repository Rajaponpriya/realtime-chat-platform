package com.realtimechat.chat.controller;

import com.realtimechat.chat.entity.ChatRoom;
import com.realtimechat.chat.service.ChatRoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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
    public ResponseEntity<ChatRoom> createRoom(@RequestBody Map<String, String> request) {
        String name = request.get("name");
        ChatRoom createdRoom = chatRoomService.createRoom(name);
        return ResponseEntity.ok(createdRoom);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChatRoom> getRoomById(@PathVariable Long id) {
        ChatRoom room = chatRoomService.getRoomById(id);
        return ResponseEntity.ok(room);
    }
}