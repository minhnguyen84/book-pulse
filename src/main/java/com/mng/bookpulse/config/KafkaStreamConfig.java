package com.mng.bookpulse.config;

import com.mng.bookpulse.dto.LikeEvent;
import com.mng.bookpulse.service.LikeUpdateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import java.util.function.Consumer;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class KafkaStreamConfig {

    private final LikeUpdateService likeUpdateService;

    @Bean
    public Consumer<Message<LikeEvent>> processLikeEvent() {
        return message -> {
            LikeEvent likeEvent = message.getPayload();
            log.info("Received LikeEvent from Kafka: {}", likeEvent);
            try {
                likeUpdateService.processLikeEvent(likeEvent);
                log.info("Successfully processed LikeEvent for bookName: {}, author: {}, platform: {}",
                        likeEvent.getBookName(), likeEvent.getAuthorName(), likeEvent.getPlatformName());
            } catch (Exception e) {
                log.error("Error processing LikeEvent for bookName: '{}', author: '{}', platform: '{}'. Error: {}",
                        likeEvent.getBookName(), likeEvent.getAuthorName(), likeEvent.getPlatformName(), e.getMessage(), e);
            }
        };
    }
}