package com.letmehaveabreak.calendar.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "calendar_employees")
public class CalendarEmployee {

    @Id
    public Long employeeId;

    public String fullName;

    public String department;

    public String position;

    public String role;

    public LocalDate hireDate;

    public Long managerId;

    public CalendarEmployee() {}
}
