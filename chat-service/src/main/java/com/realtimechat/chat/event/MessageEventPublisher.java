package com.realtimechat.chat.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class MessageEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(MessageEventPublisher.class);

    private final JmsTemplate jmsTemplate;
    private final String queueName;

    public MessageEventPublisher(
            JmsTemplate jmsTemplate,
            @Value("${app.notifications.queue:notifications.queue}") String queueName) {

        this.jmsTemplate = jmsTemplate;
        this.queueName = queueName;
    }

    public void publishMessageSent(MessageSentEvent event) {
        try {
            jmsTemplate.convertAndSend(queueName, event);
        } catch (Exception ex) {
            log.warn("Failed to publish MessageSentEvent for message {}: {}",
                    event.messageId(), ex.getMessage());
        }
    }
}
