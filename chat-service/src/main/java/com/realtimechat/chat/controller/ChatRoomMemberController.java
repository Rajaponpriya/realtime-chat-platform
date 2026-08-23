package com.realtimechat.chat.controller;

import com.realtimechat.chat.entity.ChatRoomMember;
import com.realtimechat.chat.service.ChatRoomMemberService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class ChatRoomMemberController {

    private final ChatRoomMemberService memberService;

    public ChatRoomMemberController(
            ChatRoomMemberService memberService) {

        this.memberService = memberService;
    }

    @PostMapping("/{roomId}/members/{userId}")
    public ResponseEntity<ChatRoomMember> addMember(
            @PathVariable Long roomId,
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                memberService.addMember(roomId, userId)
        );
    }

    @GetMapping("/{roomId}/members")
    public ResponseEntity<List<ChatRoomMember>> getRoomMembers(
            @PathVariable Long roomId) {

        return ResponseEntity.ok(
                memberService.getRoomMembers(roomId)
        );
    }
}