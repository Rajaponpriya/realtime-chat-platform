package com.realtimechat.chat.event;

import java.time.LocalDateTime;

public record MessageSentEvent(
        Long messageId,
        Long roomId,
        Long senderId,
        String content,
        LocalDateTime sentAt) {
}
