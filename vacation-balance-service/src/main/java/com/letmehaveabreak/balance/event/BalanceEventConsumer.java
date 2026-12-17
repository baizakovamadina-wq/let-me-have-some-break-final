package com.letmehaveabreak.balance.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.letmehaveabreak.balance.service.VacationBalanceService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class BalanceEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(BalanceEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final VacationBalanceService service;
    private final EventPublisher publisher;

    public BalanceEventConsumer(
            ObjectMapper objectMapper,
            VacationBalanceService service,
            EventPublisher publisher) {

        this.objectMapper = objectMapper;
        this.service = service;
        this.publisher = publisher;
    }

    @KafkaListener(
        topics = "employee-registered",
        groupId = "vacation-balance-group"
    )
    public void handleEmployeeRegistered(String message)
            throws Exception {

        EmployeeRegisteredEvent event =
                objectMapper.readValue(
                        message,
                        EmployeeRegisteredEvent.class
                );

        service.registerEmployee(event);

        log.info(
                "Employee balance initialized: {}",
                event.employeeId()
        );
    }

    @KafkaListener(
        topics = "vacation-requested",
        groupId = "vacation-balance-group"
    )
    public void handleVacationRequested(String message)
            throws Exception {

        // Ignore legacy events from the initial project version.
        if (!objectMapper.readTree(message).has("employeeName")) {
            log.warn("Legacy vacation event ignored");
            return;
        }

        VacationEvent event =
                objectMapper.readValue(
                        message,
                        VacationEvent.class
                );

        VacationBalanceCheckedEvent result =
                service.reserve(event);

        publisher.publish(
                "vacation-balance-checked",
                event.employeeId().toString(),
                result
        );
    }

    @KafkaListener(
        topics = "vacation-approved",
        groupId = "vacation-balance-group"
    )
    public void handleVacationApproved(String message)
            throws Exception {

        VacationEvent event =
                objectMapper.readValue(
                        message,
                        VacationEvent.class
                );

        VacationBalanceUpdatedEvent result =
                service.finalizeReservation(event, true);

        publisher.publish(
                "vacation-balance-updated",
                event.employeeId().toString(),
                result
        );
    }

    @KafkaListener(
        topics = "vacation-rejected",
        groupId = "vacation-balance-group"
    )
    public void handleVacationRejected(String message)
            throws Exception {

        VacationEvent event =
                objectMapper.readValue(
                        message,
                        VacationEvent.class
                );

        VacationBalanceUpdatedEvent result =
                service.finalizeReservation(event, false);

        publisher.publish(
                "vacation-balance-updated",
                event.employeeId().toString(),
                result
        );
    }
}
