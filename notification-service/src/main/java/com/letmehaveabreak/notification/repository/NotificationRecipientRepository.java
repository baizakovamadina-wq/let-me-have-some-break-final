package com.letmehaveabreak.notification.repository;

import com.letmehaveabreak.notification.entity.NotificationRecipient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRecipientRepository
        extends JpaRepository<NotificationRecipient, Long> {

    List<NotificationRecipient> findByRole(String role);
}
