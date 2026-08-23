package com.realtimechat.chat.repository;

import com.realtimechat.chat.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByRoomIdOrderByIdAsc(Long roomId);
}