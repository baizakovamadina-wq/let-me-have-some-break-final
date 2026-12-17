package com.letmehaveabreak.calendar.repository;

import com.letmehaveabreak.calendar.entity.CalendarEmployee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CalendarEmployeeRepository
        extends JpaRepository<CalendarEmployee, Long> {

    List<CalendarEmployee> findByDepartment(String department);

    List<CalendarEmployee> findAllByOrderByFullNameAsc();
}
