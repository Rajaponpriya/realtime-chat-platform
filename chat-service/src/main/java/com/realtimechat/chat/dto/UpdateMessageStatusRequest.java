package com.realtimechat.chat.dto;

import com.realtimechat.chat.entity.MessageStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateMessageStatusRequest {

    @NotNull(message = "Status is required")
    private MessageStatus status;

    public UpdateMessageStatusRequest() {
    }

    public MessageStatus getStatus() {
        return status;
    }

    public void setStatus(MessageStatus status) {
        this.status = status;
    }
}
