package com.realtimechat.chat.repository;

import com.realtimechat.chat.entity.ChatRoomMember;
import org.springframework.data.jpa.repository.JpaRepository;   

import java.util.List;

public interface ChatRoomMemberRepository extends JpaRepository<ChatRoomMember, Long> {
    List<ChatRoomMember> findByRoomId(Long roomId);
    List<ChatRoomMember> findByUserId(Long userId);
    boolean existsByRoomIdAndUserId(Long roomId, Long userId);
}