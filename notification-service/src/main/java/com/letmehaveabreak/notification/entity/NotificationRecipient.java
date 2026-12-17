package com.letmehaveabreak.notification.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "notification_recipients")
public class NotificationRecipient {

    @Id
    public Long employeeId;

    public String fullName;

    public String email;

    public String department;

    public String role;

    public NotificationRecipient() {}
}
