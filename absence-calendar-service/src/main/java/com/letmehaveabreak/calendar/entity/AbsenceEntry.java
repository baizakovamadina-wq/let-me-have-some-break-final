package com.letmehaveabreak.calendar.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "absence_entries")
public class AbsenceEntry {

    @Id
    public Long requestId;

    @Column(nullable = false)
    public Long employeeId;

    public String employeeName;

    public String department;

    public LocalDate startDate;

    public LocalDate endDate;

    public int days;

    public String status;

    public String reason;

    public LocalDateTime updatedAt = LocalDateTime.now();

    @Version
    public Long version;

    public AbsenceEntry() {}

    public String getColor() {

        if (status == null) {
            return "#FFFFFF";
        }

        return switch (status) {

            case "PENDING" -> "#FFFFFF";

            case "MANAGER_APPROVED" -> "#FEF08A";

            case "APPROVED" -> "#86EFAC";

            case "REJECTED" -> "#FCA5A5";

            default -> "#E5E7EB";
        };
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
