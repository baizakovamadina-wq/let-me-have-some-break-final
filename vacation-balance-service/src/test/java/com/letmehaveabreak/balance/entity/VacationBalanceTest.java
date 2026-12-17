package com.letmehaveabreak.balance.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VacationBalanceTest {

    @Test
    void newBalanceShouldBeZero() {
        VacationBalance balance = new VacationBalance();

        assertEquals(0, balance.getAvailableDays());
    }

    @Test
    void shouldCalculateAvailableDays() {
        VacationBalance balance = new VacationBalance();

        balance.accruedDays = 36;
        balance.usedDays = 5;
        balance.reservedDays = 3;

        assertEquals(28, balance.getAvailableDays());
    }

    @Test
    void reservationShouldReduceAvailableDays() {
        VacationBalance balance = new VacationBalance();

        balance.accruedDays = 36;
        balance.reservedDays = 5;

        assertEquals(31, balance.getAvailableDays());
    }

    @Test
    void approvalShouldNotDeductDaysTwice() {
        VacationBalance balance = new VacationBalance();

        balance.accruedDays = 36;
        balance.reservedDays = 5;

        int beforeApproval = balance.getAvailableDays();

        balance.reservedDays -= 5;
        balance.usedDays += 5;

        assertEquals(beforeApproval, balance.getAvailableDays());
        assertEquals(31, balance.getAvailableDays());
    }

    @Test
    void rejectionShouldRestoreReservedDays() {
        VacationBalance balance = new VacationBalance();

        balance.accruedDays = 36;
        balance.usedDays = 5;
        balance.reservedDays = 23;

        assertEquals(8, balance.getAvailableDays());

        balance.reservedDays -= 20;

        assertEquals(28, balance.getAvailableDays());
    }
}
