package com.letmehaveabreak.request;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// @Component
public class VacationEventConsumer {

    private final VacationRequestRepository repository;
    private final ObjectMapper objectMapper;

    public VacationEventConsumer(
            VacationRequestRepository repository,
            ObjectMapper objectMapper) {

        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    @KafkaListener(
            topics = "vacation-processed",
            groupId = "vacation-request-group"
    )
    public void consumeVacationProcessed(String message) throws Exception {

        VacationProcessedEvent event = objectMapper.readValue(
                message,
                VacationProcessedEvent.class
        );

        VacationRequest request = repository
                .findById(event.requestId())
                .orElseThrow(() -> new IllegalStateException(
                        "Vacation request not found"
                ));

        if (!"PENDING".equals(request.getStatus())) {
            return;
        }

        request.setStatus(event.status());

        repository.save(request);

        System.out.println(
                "Vacation request " + event.requestId()
                        + " updated to " + event.status()
        );
    }
}
