package com.letmehaveabreak.notification.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "vacation_snapshots")
public class VacationSnapshot {

    @Id
    public Long requestId;

    public Long employeeId;

    public String employeeName;

    public String department;

    public LocalDate startDate;

    public LocalDate endDate;

    public int days;

    public String status;

    public boolean deducted = false;

    public VacationSnapshot() {}
}
