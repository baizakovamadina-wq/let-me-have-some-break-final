package com.letmehaveabreak.calendar.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.letmehaveabreak.calendar.service.CalendarService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class CalendarEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(CalendarEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final CalendarService service;

    public CalendarEventConsumer(
            ObjectMapper objectMapper,
            CalendarService service) {

        this.objectMapper = objectMapper;
        this.service = service;
    }

    @KafkaListener(
        topics = "employee-registered",
        groupId = "absence-calendar-group"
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
                "Calendar employee registered: {}",
                event.employeeId()
        );
    }

    @KafkaListener(
        topics = {
            "vacation-requested",
            "vacation-status-changed"
        },
        groupId = "absence-calendar-group"
    )
    public void handleVacationEvent(String message)
            throws Exception {

        if (!objectMapper.readTree(message).has("employeeName")) {
            log.warn("Legacy vacation event ignored");
            return;
        }

        VacationEvent event =
                objectMapper.readValue(
                        message,
                        VacationEvent.class
                );

        service.updateVacation(event);

        log.info(
                "Calendar updated: request={}, status={}",
                event.requestId(),
                event.status()
        );
    }
}
