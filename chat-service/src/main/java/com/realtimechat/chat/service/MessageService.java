package com.realtimechat.chat.service;

import com.realtimechat.chat.dto.CreateMessageRequest;
import com.realtimechat.chat.entity.Message;
import com.realtimechat.chat.entity.MessageStatus;
import com.realtimechat.chat.event.MessageEventPublisher;
import com.realtimechat.chat.event.MessageSentEvent;
import com.realtimechat.chat.exception.NotFoundException;
import com.realtimechat.chat.repository.ChatRoomMemberRepository;
import com.realtimechat.chat.repository.ChatRoomRepository;
import com.realtimechat.chat.repository.MessageRepository;
import com.realtimechat.chat.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;
    private final ChatRoomMemberRepository chatRoomMemberRepository;
    private final MessageEventPublisher messageEventPublisher;

    public MessageService(
            MessageRepository messageRepository,
            ChatRoomRepository chatRoomRepository,
            UserRepository userRepository,
            ChatRoomMemberRepository chatRoomMemberRepository,
            MessageEventPublisher messageEventPublisher) {

        this.messageRepository = messageRepository;
        this.chatRoomRepository = chatRoomRepository;
        this.userRepository = userRepository;
        this.chatRoomMemberRepository = chatRoomMemberRepository;
        this.messageEventPublisher = messageEventPublisher;
    }

    public Message createMessage(CreateMessageRequest request) {

        chatRoomRepository.findById(request.getRoomId())
                .orElseThrow(() ->
                        new NotFoundException("Chat room not found"));

        userRepository.findById(request.getSenderId())
                .orElseThrow(() ->
                        new NotFoundException("User not found"));

        boolean isMember =
                chatRoomMemberRepository.existsByRoomIdAndUserId(
                        request.getRoomId(),
                        request.getSenderId()
                );

        if (!isMember) {
            throw new NotFoundException("User is not a member of this chat room");
        }

        Message message = new Message(
                request.getRoomId(),
                request.getSenderId(),
                request.getContent().trim()
        );

        Message saved = messageRepository.save(message);

        publishMessageSent(saved);

        return saved;
    }

    public List<Message> getMessagesByRoom(Long roomId, int page, int size) {
        return messageRepository.findByRoomIdOrderByIdAsc(
                roomId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"))
        ).getContent();
    }

    public Message updateMessageStatus(Long messageId, MessageStatus status) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new NotFoundException("Message not found"));

        message.setStatus(status);

        return messageRepository.save(message);
    }

    private void publishMessageSent(Message message) {
        MessageSentEvent event = new MessageSentEvent(
                message.getId(),
                message.getRoomId(),
                message.getSenderId(),
                message.getContent(),
                message.getCreatedAt()
        );

        messageEventPublisher.publishMessageSent(event);
    }
}
