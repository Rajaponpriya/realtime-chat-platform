package com.realtimechat.chat.service;

import com.realtimechat.chat.dto.MemberResponse;
import com.realtimechat.chat.entity.ChatRoom;
import com.realtimechat.chat.entity.ChatRoomMember;
import com.realtimechat.chat.entity.User;
import com.realtimechat.chat.exception.DuplicateResourceException;
import com.realtimechat.chat.exception.NotFoundException;
import com.realtimechat.chat.repository.ChatRoomMemberRepository;
import com.realtimechat.chat.repository.ChatRoomRepository;
import com.realtimechat.chat.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public MemberResponse addMember(Long roomId, Long userId) {

        ChatRoom room = roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new NotFoundException("Chat room not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new NotFoundException("User not found"));

        if (memberRepository.existsByRoomIdAndUserId(roomId, userId)) {
            throw new DuplicateResourceException(
                    "User is already a member of this room");
        }

        ChatRoomMember member =
                new ChatRoomMember(room, user);

        return toResponse(memberRepository.save(member));
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> getRoomMembers(Long roomId) {

        return memberRepository.findByRoomId(roomId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> getUserRooms(Long userId) {

        return memberRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private MemberResponse toResponse(ChatRoomMember member) {
        User user = member.getUser();

        return new MemberResponse(
                user.getId(),
                user.getUsername(),
                user.getDisplayName()
        );
    }
}
