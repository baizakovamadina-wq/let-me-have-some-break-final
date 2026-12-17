package com.letmehaveabreak.notification.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.letmehaveabreak.notification.service.NotificationService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class NotificationEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(NotificationEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final NotificationService service;

    public NotificationEventConsumer(
            ObjectMapper objectMapper,
            NotificationService service) {

        this.objectMapper = objectMapper;
        this.service = service;
    }

    @KafkaListener(
        topics = {
            "employee-registered",
            "vacation-status-changed",
            "vacation-balance-updated"
        },
        groupId = "notification-group",
        concurrency = "1"
    )
    public void handleEvent(
            String message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic)
            throws Exception {

        switch (topic) {

            case "employee-registered" ->
                service.registerEmployee(
                    objectMapper.readValue(
                        message,
                        EmployeeRegisteredEvent.class
                    )
                );

            case "vacation-status-changed" ->
                service.handleStatusChanged(
                    objectMapper.readValue(
                        message,
                        VacationEvent.class
                    )
                );

            case "vacation-balance-updated" ->
                service.handleBalanceUpdated(
                    objectMapper.readValue(
                        message,
                        VacationBalanceUpdatedEvent.class
                    )
                );
        }

        log.info("Notification event processed: {}", topic);
    }
}
