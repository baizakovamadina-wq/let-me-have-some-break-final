package com.letmehaveabreak.request.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.letmehaveabreak.request.entity.*;
import com.letmehaveabreak.request.repository.VacationApplicationRepository;
import com.letmehaveabreak.request.service.VacationApprovalService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class BalanceEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(BalanceEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final VacationApplicationRepository repository;
    private final VacationApprovalService service;

    public BalanceEventConsumer(
            ObjectMapper objectMapper,
            VacationApplicationRepository repository,
            VacationApprovalService service) {

        this.objectMapper = objectMapper;
        this.repository = repository;
        this.service = service;
    }

    @KafkaListener(
        topics = "vacation-balance-checked",
        groupId = "vacation-approval-group"
    )
    public void handleBalanceChecked(String message)
            throws Exception {

        VacationBalanceCheckedEvent event =
                objectMapper.readValue(
                        message,
                        VacationBalanceCheckedEvent.class
                );

        synchronized (service) {

            VacationApplication vacation =
                    service.getById(event.requestId());

            if (!vacation.employeeId.equals(event.employeeId())) {
                throw new IllegalArgumentException(
                        "Employee ID mismatch"
                );
            }

            if (vacation.balanceChecked) {
                log.info("Balance already checked for request {}",
                        vacation.id);
                return;
            }

            vacation.balanceChecked = true;
            vacation.balanceReserved = event.accepted();
            vacation.endDate = event.endDate();

            if (!event.accepted()) {

                vacation.status = VacationStatus.REJECTED;
                vacation.rejectionReason = event.reason();
                vacation.currentApproverId = null;
            }

            VacationApplication saved =
                    repository.save(vacation);

            service.publish(
                    "vacation-status-changed",
                    saved
            );

            log.info(
                    "Balance checked: request={}, accepted={}",
                    saved.id,
                    event.accepted()
            );
        }
    }

    @KafkaListener(
        topics = "vacation-balance-updated",
        groupId = "vacation-approval-group"
    )
    public void handleBalanceUpdated(String message)
            throws Exception {

        VacationBalanceUpdatedEvent event =
                objectMapper.readValue(
                        message,
                        VacationBalanceUpdatedEvent.class
                );

        synchronized (service) {

            VacationApplication vacation =
                    service.getById(event.requestId());

            if (!vacation.employeeId.equals(event.employeeId())) {
                throw new IllegalArgumentException(
                        "Employee ID mismatch"
                );
            }

            if (vacation.balanceFinalized) {
                return;
            }

            boolean deducted =
                    "DEDUCTED".equals(event.action())
                    && vacation.status == VacationStatus.APPROVED;

            boolean released =
                    "RELEASED".equals(event.action())
                    && vacation.status == VacationStatus.REJECTED;

            if (deducted || released) {

                vacation.balanceFinalized = true;
                vacation.balanceReserved = false;

                repository.save(vacation);

                log.info(
                        "Balance finalized: request={}, action={}",
                        vacation.id,
                        event.action()
                );
            }
        }
    }
}
