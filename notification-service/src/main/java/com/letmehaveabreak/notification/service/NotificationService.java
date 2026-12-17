package com.letmehaveabreak.notification.service;

import com.letmehaveabreak.notification.entity.*;
import com.letmehaveabreak.notification.repository.*;
import com.letmehaveabreak.notification.event.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class NotificationService {

    private final NotificationRepository notifications;
    private final NotificationRecipientRepository recipients;
    private final VacationSnapshotRepository snapshots;

    public NotificationService(
            NotificationRepository notifications,
            NotificationRecipientRepository recipients,
            VacationSnapshotRepository snapshots) {

        this.notifications = notifications;
        this.recipients = recipients;
        this.snapshots = snapshots;
    }

    @Transactional
    public void registerEmployee(EmployeeRegisteredEvent event) {

        NotificationRecipient recipient = new NotificationRecipient();

        recipient.employeeId = event.employeeId();
        recipient.fullName = event.fullName();
        recipient.email = event.email();
        recipient.department = event.department();
        recipient.role = event.role();

        recipients.save(recipient);

        if ("HR".equals(recipient.role)) {
            snapshots.findAll().forEach(this::notifyFinalApproval);
        }
    }

    @Transactional
    public void handleStatusChanged(VacationEvent event) {

        VacationSnapshot snapshot = snapshots
                .findById(event.requestId())
                .orElseGet(VacationSnapshot::new);

        if (rank(snapshot.status) > rank(event.status())) {
            return;
        }

        if (rank(snapshot.status) == 3
                && !Objects.equals(snapshot.status, event.status())) {
            return;
        }

        snapshot.requestId = event.requestId();
        snapshot.employeeId = event.employeeId();
        snapshot.employeeName = event.employeeName();
        snapshot.department = event.department();
        snapshot.startDate = event.startDate();
        snapshot.endDate = event.endDate();
        snapshot.days = event.days();
        snapshot.status = event.status();

        snapshots.save(snapshot);

        switch (event.status()) {

            case "PENDING" -> {

                if (event.currentApproverId() != null) {

                    createNotification(
                        event.currentApproverId(),
                        event.requestId(),
                        "APPROVAL_REQUIRED",
                        "New vacation request",
                        event.employeeName()
                            + " requested "
                            + event.days()
                            + " vacation days from "
                            + event.startDate()
                            + " to "
                            + event.endDate()
                    );
                }
            }

            case "MANAGER_APPROVED" -> {

                createNotification(
                    event.employeeId(),
                    event.requestId(),
                    "MANAGER_APPROVED",
                    "Manager approved your vacation",
                    "Your request is waiting for final approval."
                );

                if (event.currentApproverId() != null) {

                    createNotification(
                        event.currentApproverId(),
                        event.requestId(),
                        "FINAL_APPROVAL_REQUIRED",
                        "Final approval required",
                        event.employeeName()
                            + "'s vacation has been approved "
                            + "by the department head."
                    );
                }
            }

            case "APPROVED" -> notifyFinalApproval(snapshot);

            case "REJECTED" -> createNotification(
                event.employeeId(),
                event.requestId(),
                "VACATION_REJECTED",
                "Vacation rejected",
                "Your vacation request was rejected. Reason: "
                    + Objects.toString(
                        event.reason(),
                        "Not specified"
                    )
            );
        }
    }

    @Transactional
    public void handleBalanceUpdated(
            VacationBalanceUpdatedEvent event) {

        if (!"DEDUCTED".equals(event.action())) {
            return;
        }

        VacationSnapshot snapshot = snapshots
                .findById(event.requestId())
                .orElseGet(VacationSnapshot::new);

        snapshot.requestId = event.requestId();
        snapshot.employeeId = event.employeeId();
        snapshot.deducted = true;

        snapshots.save(snapshot);

        notifyFinalApproval(snapshot);
    }

    private void notifyFinalApproval(VacationSnapshot snapshot) {

        if (!"APPROVED".equals(snapshot.status)
                || !snapshot.deducted) {
            return;
        }

        createNotification(
            snapshot.employeeId,
            snapshot.requestId,
            "VACATION_APPROVED",
            "Vacation approved",
            "Your vacation from "
                + snapshot.startDate
                + " to "
                + snapshot.endDate
                + " has been approved. "
                + snapshot.days
                + " days were deducted from your balance."
        );

        for (NotificationRecipient hr :
                recipients.findByRole("HR")) {

            createNotification(
                hr.employeeId,
                snapshot.requestId,
                "PREPARE_DOCUMENTS",
                "Prepare vacation documents",
                snapshot.employeeName
                    + " from "
                    + snapshot.department
                    + " has an approved vacation from "
                    + snapshot.startDate
                    + " to "
                    + snapshot.endDate
                    + ". Vacation days: "
                    + snapshot.days
                    + ". Please prepare the vacation order."
            );
        }
    }

    private void createNotification(
            Long recipientId,
            Long requestId,
            String type,
            String title,
            String message) {

        String eventKey =
                requestId + ":" + recipientId + ":" + type;

        if (notifications.existsByEventKey(eventKey)) {
            return;
        }

        Notification notification = new Notification();

        notification.eventKey = eventKey;
        notification.recipientId = recipientId;
        notification.requestId = requestId;
        notification.type = type;
        notification.title = title;
        notification.message = message;

        notifications.save(notification);
    }

    private int rank(String status) {

        if (status == null) {
            return 0;
        }

        return switch (status) {
            case "PENDING" -> 1;
            case "MANAGER_APPROVED" -> 2;
            case "APPROVED", "REJECTED" -> 3;
            default -> 0;
        };
    }

    public List<Notification> getAll() {
        return notifications.findAllByOrderByCreatedAtDesc();
    }

    public List<Notification> getByRecipient(Long recipientId) {
        return notifications
                .findByRecipientIdOrderByCreatedAtDesc(recipientId);
    }

    public long getUnreadCount(Long recipientId) {
        return notifications
                .countByRecipientIdAndIsReadFalse(recipientId);
    }

    @Transactional
    public Notification markAsRead(Long id) {

        Notification notification = notifications
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"
                ));

        notification.isRead = true;
        notification.readAt = LocalDateTime.now();

        return notifications.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long recipientId) {

        List<Notification> unread = notifications
                .findByRecipientIdAndIsReadFalse(recipientId);

        for (Notification notification : unread) {
            notification.isRead = true;
            notification.readAt = LocalDateTime.now();
        }

        notifications.saveAll(unread);
    }
}
