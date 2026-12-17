package com.letmehaveabreak.balance.service;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class KazakhstanHolidayServiceTest {

    private final KazakhstanHolidayService service =
            new KazakhstanHolidayService();

    @Test
    void shouldRecognizeIndependenceDay() {
        assertTrue(service.isHoliday(
                LocalDate.of(2026, 12, 16)));
    }

    @Test
    void shouldRecognizeRegularDay() {
        assertFalse(service.isHoliday(
                LocalDate.of(2026, 12, 17)));
    }

    @Test
    void shouldCalculateRegularVacation() {
        assertEquals(
                LocalDate.of(2027, 1, 22),
                service.calculateEndDate(
                        LocalDate.of(2027, 1, 18), 5));
    }

    @Test
    void shouldSkipPublicHoliday() {
        assertEquals(
                LocalDate.of(2026, 12, 17),
                service.calculateEndDate(
                        LocalDate.of(2026, 12, 15), 2));
    }

    @Test
    void shouldSkipNauryzHolidays() {
        assertEquals(
                LocalDate.of(2027, 3, 25),
                service.calculateEndDate(
                        LocalDate.of(2027, 3, 20), 3));
    }

    @Test
    void shouldCountVacationDaysWithoutHolidays() {
        assertEquals(
                2,
                service.calculateVacationDays(
                        LocalDate.of(2026, 12, 15),
                        LocalDate.of(2026, 12, 17)));
    }

    @Test
    void shouldRejectInvalidVacationDuration() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateEndDate(
                        LocalDate.of(2027, 1, 18), 0));
    }
}
