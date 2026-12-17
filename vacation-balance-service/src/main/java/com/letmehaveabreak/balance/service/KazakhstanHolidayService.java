package com.letmehaveabreak.balance.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.MonthDay;
import java.util.Set;

@Service
public class KazakhstanHolidayService {

    private static final Set<MonthDay> HOLIDAYS = Set.of(
            MonthDay.of(1, 1),
            MonthDay.of(1, 2),
            MonthDay.of(3, 8),
            MonthDay.of(3, 21),
            MonthDay.of(3, 22),
            MonthDay.of(3, 23),
            MonthDay.of(5, 1),
            MonthDay.of(5, 7),
            MonthDay.of(5, 9),
            MonthDay.of(7, 6),
            MonthDay.of(8, 30),
            MonthDay.of(10, 25),
            MonthDay.of(12, 16)
    );

    public boolean isHoliday(LocalDate date) {
        return HOLIDAYS.contains(MonthDay.from(date));
    }

    public LocalDate calculateEndDate(
            LocalDate startDate,
            int requestedDays) {

        if (requestedDays <= 0) {
            throw new IllegalArgumentException(
                    "Vacation days must be positive"
            );
        }

        LocalDate current = startDate;
        int countedDays = 0;

        while (true) {

            if (!isHoliday(current)) {
                countedDays++;
            }

            if (countedDays == requestedDays) {
                return current;
            }

            current = current.plusDays(1);
        }
    }

    public int calculateVacationDays(
            LocalDate startDate,
            LocalDate endDate) {

        int days = 0;

        for (LocalDate date = startDate;
             !date.isAfter(endDate);
             date = date.plusDays(1)) {

            if (!isHoliday(date)) {
                days++;
            }
        }

        return days;
    }
}
