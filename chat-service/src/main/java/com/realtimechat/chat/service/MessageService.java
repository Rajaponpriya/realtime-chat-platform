package com.realtimechat.chat.service;

import com.realtimechat.chat.dto.CreateMessageRequest;
import com.realtimechat.chat.entity.Message;
import com.realtimechat.chat.repository.ChatRoomMemberRepository;
import com.realtimechat.chat.repository.ChatRoomRepository;
import com.realtimechat.chat.repository.MessageRepository;
import com.realtimechat.chat.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;
    private final ChatRoomMemberRepository chatRoomMemberRepository;

    public MessageService(
            MessageRepository messageRepository,
            ChatRoomRepository chatRoomRepository,
            UserRepository userRepository,
            ChatRoomMemberRepository chatRoomMemberRepository) {

        this.messageRepository = messageRepository;
        this.chatRoomRepository = chatRoomRepository;
        this.userRepository = userRepository;
        this.chatRoomMemberRepository = chatRoomMemberRepository;
    }

    public Message createMessage(CreateMessageRequest request) {

        if (request.getRoomId() == null) {
            throw new RuntimeException("Room ID is required");
        }

        if (request.getSenderId() == null) {
            throw new RuntimeException("Sender ID is required");
        }

        if (request.getContent() == null ||
                request.getContent().trim().isEmpty()) {

            throw new RuntimeException("Message content is required");
        }

        chatRoomRepository.findById(request.getRoomId())
                .orElseThrow(() ->
                        new RuntimeException("Chat room not found"));

        userRepository.findById(request.getSenderId())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        boolean isMember =
                chatRoomMemberRepository.existsByRoomIdAndUserId(
                        request.getRoomId(),
                        request.getSenderId()
                );

        if (!isMember) {
            throw new RuntimeException(
                    "User is not a member of this chat room"
            );
        }

        Message message = new Message(
                request.getRoomId(),
                request.getSenderId(),
                request.getContent().trim()
        );

        return messageRepository.save(message);
    }

    public List<Message> getMessagesByRoom(Long roomId) {
        return messageRepository.findByRoomIdOrderByIdAsc(roomId);
    }
}