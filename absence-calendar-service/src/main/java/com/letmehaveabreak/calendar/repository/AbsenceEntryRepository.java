package com.letmehaveabreak.calendar.repository;

import com.letmehaveabreak.calendar.entity.AbsenceEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AbsenceEntryRepository
        extends JpaRepository<AbsenceEntry, Long> {

    List<AbsenceEntry> findByEmployeeId(Long employeeId);

    List<AbsenceEntry> findByDepartment(String department);

    List<AbsenceEntry> findByStatus(String status);

    @Query("""
        SELECT a FROM AbsenceEntry a
        WHERE a.startDate <= :endDate
        AND COALESCE(a.endDate, a.startDate) >= :startDate
        ORDER BY a.startDate
        """)
    List<AbsenceEntry> findByPeriod(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
