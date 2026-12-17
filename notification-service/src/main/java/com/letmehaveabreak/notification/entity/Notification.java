package com.letmehaveabreak.notification.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true)
    public String eventKey;

    @Column(nullable = false)
    public Long recipientId;

    public Long requestId;

    public String type;

    public String title;

    @Column(length = 2000)
    public String message;

    public boolean isRead = false;

    public LocalDateTime createdAt = LocalDateTime.now();

    public LocalDateTime readAt;

    public Notification() {}
}
