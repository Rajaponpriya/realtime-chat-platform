package com.realtimechat.chat.service;

import com.realtimechat.chat.entity.ChatRoom;
import com.realtimechat.chat.exception.NotFoundException;
import com.realtimechat.chat.repository.ChatRoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;

    public ChatRoomService(ChatRoomRepository chatRoomRepository) {
        this.chatRoomRepository = chatRoomRepository;
    }

    public List<ChatRoom> getAllRooms() {
        return chatRoomRepository.findAll();
    }

    public ChatRoom createRoom(String name) {
        ChatRoom chatRoom = new ChatRoom(name.trim());
        return chatRoomRepository.save(chatRoom);
    }

    public ChatRoom getRoomById(Long id) {
        return chatRoomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Chat room not found"));
    }
}
