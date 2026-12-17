package com.letmehaveabreak.notification.repository;

import com.letmehaveabreak.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    boolean existsByEventKey(String eventKey);

    List<Notification>
        findByRecipientIdOrderByCreatedAtDesc(Long recipientId);

    List<Notification>
        findByRecipientIdAndIsReadFalse(Long recipientId);

    long countByRecipientIdAndIsReadFalse(Long recipientId);

    List<Notification> findAllByOrderByCreatedAtDesc();
}
