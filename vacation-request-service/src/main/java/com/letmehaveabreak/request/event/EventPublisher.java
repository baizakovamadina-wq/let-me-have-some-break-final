package com.letmehaveabreak.request.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

@Component
public class EventPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(EventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public EventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(String topic, String key, Object event) {

        try {
            String json = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(topic, key, json)
                    .get(10, TimeUnit.SECONDS);

            log.info("Event published to {}: {}", topic, json);

        } catch (Exception e) {

            log.error("Failed to publish event to {}", topic, e);

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Kafka event publishing failed",
                    e
            );
        }
    }
}
