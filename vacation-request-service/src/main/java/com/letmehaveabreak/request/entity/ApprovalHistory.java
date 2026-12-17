package com.letmehaveabreak.request.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "approval_history")
public class ApprovalHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long requestId;

    public Long approverId;

    public String approverName;

    public String approverRole;

    public String action;

    public String previousStatus;

    public String newStatus;

    public String comment;

    public LocalDateTime createdAt = LocalDateTime.now();

    public ApprovalHistory() {}
}
