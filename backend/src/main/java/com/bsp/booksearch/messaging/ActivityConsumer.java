package com.bsp.booksearch.messaging;

import com.bsp.booksearch.config.RabbitMQConfig;
import com.bsp.booksearch.domain.entity.ActivityEvent;
import com.bsp.booksearch.domain.entity.User;
import com.bsp.booksearch.repository.ActivityEventRepository;
import com.bsp.booksearch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ActivityConsumer {

    private final ActivityEventRepository activityEventRepository;
    private final UserRepository userRepository;

    @RabbitListener(queues = RabbitMQConfig.ACTIVITY_QUEUE)
    public void handleActivity(Map<String, Object> event) {
        try {
            Long userId = ((Number) event.get("userId")).longValue();
            String eventType = (String) event.get("eventType");
            String entityType = (String) event.get("entityType");
            Long entityId = ((Number) event.get("entityId")).longValue();
            String dataJson = (String) event.get("dataJson");

            User user = userRepository.findById(userId).orElse(null);
            if (user == null) return;

            ActivityEvent activityEvent = ActivityEvent.builder()
                    .user(user)
                    .eventType(eventType)
                    .entityType(entityType)
                    .entityId(entityId)
                    .dataJson(dataJson)
                    .build();

            activityEventRepository.save(activityEvent);
        } catch (Exception e) {
            log.error("Error processing activity event: {}", e.getMessage());
        }
    }
}
