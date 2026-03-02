package com.bsp.booksearch.messaging;

import com.bsp.booksearch.config.RabbitMQConfig;
import com.bsp.booksearch.domain.entity.Notification;
import com.bsp.booksearch.domain.entity.User;
import com.bsp.booksearch.repository.NotificationRepository;
import com.bsp.booksearch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void handleNotification(Map<String, Object> event) {
        try {
            Long userId = ((Number) event.get("userId")).longValue();
            String type = (String) event.get("type");
            String title = (String) event.get("title");
            String message = (String) event.get("message");

            User user = userRepository.findById(userId).orElse(null);
            if (user == null) return;

            Notification notification = Notification.builder()
                    .user(user)
                    .type(type)
                    .title(title)
                    .message(message)
                    .build();

            notification = notificationRepository.save(notification);

            // Push via WebSocket
            messagingTemplate.convertAndSend(
                    "/topic/notifications/" + userId,
                    Map.of(
                            "id", notification.getId(),
                            "type", type,
                            "title", title,
                            "message", message,
                            "createdAt", notification.getCreatedAt().toString()
                    )
            );
        } catch (Exception e) {
            log.error("Error processing notification: {}", e.getMessage());
        }
    }
}
