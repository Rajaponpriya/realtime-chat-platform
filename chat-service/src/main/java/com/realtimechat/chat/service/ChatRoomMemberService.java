package com.realtimechat.chat.service;

import com.realtimechat.chat.entity.ChatRoom;
import com.realtimechat.chat.entity.ChatRoomMember;
import com.realtimechat.chat.entity.User;
import com.realtimechat.chat.repository.ChatRoomMemberRepository;
import com.realtimechat.chat.repository.ChatRoomRepository;
import com.realtimechat.chat.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatRoomMemberService {

    private final ChatRoomMemberRepository memberRepository;
    private final ChatRoomRepository roomRepository;
    private final UserRepository userRepository;

    public ChatRoomMemberService(
            ChatRoomMemberRepository memberRepository,
            ChatRoomRepository roomRepository,
            UserRepository userRepository) {

        this.memberRepository = memberRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    public ChatRoomMember addMember(Long roomId, Long userId) {

        ChatRoom room = roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new RuntimeException("Chat room not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (memberRepository.existsByRoomIdAndUserId(roomId, userId)) {
            throw new RuntimeException(
                    "User is already a member of this room"
            );
        }

        ChatRoomMember member =
                new ChatRoomMember(room, user);

        return memberRepository.save(member);
    }

    public List<ChatRoomMember> getRoomMembers(Long roomId) {

        return memberRepository.findByRoomId(roomId);
    }

    public List<ChatRoomMember> getUserRooms(Long userId) {

        return memberRepository.findByUserId(userId);
    }
}