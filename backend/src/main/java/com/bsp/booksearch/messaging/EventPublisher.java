package com.bsp.booksearch.messaging;

import com.bsp.booksearch.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishNotification(Long userId, String type, String title, String message) {
        Map<String, Object> event = Map.of(
                "userId", userId,
                "type", type,
                "title", title,
                "message", message
        );
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, "notification." + type, event);
        } catch (Exception e) {
            log.error("Failed to publish notification event: {}", e.getMessage());
        }
    }

    public void publishActivity(Long userId, String eventType, String entityType, Long entityId, String dataJson) {
        Map<String, Object> event = Map.of(
                "userId", userId,
                "eventType", eventType,
                "entityType", entityType,
                "entityId", entityId,
                "dataJson", dataJson != null ? dataJson : ""
        );
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, "activity." + eventType, event);
        } catch (Exception e) {
            log.error("Failed to publish activity event: {}", e.getMessage());
        }
    }
}
