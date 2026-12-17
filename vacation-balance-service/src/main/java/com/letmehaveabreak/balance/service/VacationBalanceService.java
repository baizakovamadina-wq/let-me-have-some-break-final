package com.letmehaveabreak.balance.service;

import com.letmehaveabreak.balance.entity.*;
import com.letmehaveabreak.balance.repository.*;
import com.letmehaveabreak.balance.event.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class VacationBalanceService {

    private final VacationBalanceRepository balances;
    private final VacationReservationRepository reservations;
    private final BalanceTransactionRepository transactions;
    private final KazakhstanHolidayService holidays;

    public VacationBalanceService(
            VacationBalanceRepository balances,
            VacationReservationRepository reservations,
            BalanceTransactionRepository transactions,
            KazakhstanHolidayService holidays) {

        this.balances = balances;
        this.reservations = reservations;
        this.transactions = transactions;
        this.holidays = holidays;
    }

    @Transactional
    public void registerEmployee(EmployeeRegisteredEvent event) {

        if (balances.existsById(event.employeeId())) {
            return;
        }

        VacationBalance balance = new VacationBalance();

        balance.employeeId = event.employeeId();
        balance.fullName = event.fullName();
        balance.department = event.department();
        balance.hireDate = event.hireDate();

        refreshAccrual(balance);

        balances.save(balance);
    }

    private void refreshAccrual(VacationBalance balance) {

        long months = Math.max(
                0,
                ChronoUnit.MONTHS.between(
                        balance.hireDate,
                        LocalDate.now()
                )
        );

        int calculatedDays = (int) months * 2;

        if (calculatedDays > balance.accruedDays) {

            int before = balance.getAvailableDays();
            int difference = calculatedDays - balance.accruedDays;

            balance.accruedDays = calculatedDays;

            recordTransaction(
                    balance,
                    null,
                    "ACCRUAL",
                    difference,
                    before,
                    "Vacation days accrued"
            );
        }
    }

    @Transactional
    public VacationBalanceCheckedEvent reserve(VacationEvent event) {

        VacationBalance balance = findForUpdate(event.employeeId());

        refreshAccrual(balance);

        VacationReservation existing =
                reservations.findById(event.requestId())
                        .orElse(null);

        if (existing != null) {

            if (!existing.employeeId.equals(event.employeeId())) {
                throw new IllegalArgumentException(
                        "Reservation employee mismatch"
                );
            }

            return checkedEvent(existing, balance);
        }

        LocalDate endDate = holidays.calculateEndDate(
                event.startDate(),
                event.days()
        );

        VacationReservation reservation = new VacationReservation();

        reservation.requestId = event.requestId();
        reservation.employeeId = event.employeeId();
        reservation.startDate = event.startDate();
        reservation.endDate = endDate;
        reservation.days = event.days();

        boolean overlaps = reservations
                .findByEmployeeId(event.employeeId())
                .stream()
                .filter(r ->
                        r.status == ReservationStatus.RESERVED
                        || r.status == ReservationStatus.DEDUCTED
                )
                .anyMatch(r ->
                        !r.endDate.isBefore(event.startDate())
                        && !r.startDate.isAfter(endDate)
                );

        if (overlaps) {

            reservation.status = ReservationStatus.REJECTED;
            reservation.reason = "Vacation dates overlap";

        } else if (balance.getAvailableDays() < event.days()) {

            reservation.status = ReservationStatus.REJECTED;
            reservation.reason = "Insufficient vacation balance";

        } else {

            int before = balance.getAvailableDays();

            balance.reservedDays += event.days();

            reservation.status = ReservationStatus.RESERVED;
            reservation.reason = "Vacation days reserved";

            recordTransaction(
                    balance,
                    event.requestId(),
                    "RESERVED",
                    event.days(),
                    before,
                    "Days reserved for vacation request"
            );
        }

        balances.save(balance);
        reservations.save(reservation);

        return checkedEvent(reservation, balance);
    }

    @Transactional
    public VacationBalanceUpdatedEvent finalizeReservation(
            VacationEvent event,
            boolean approved) {

        VacationBalance balance = findForUpdate(event.employeeId());

        refreshAccrual(balance);

        VacationReservation reservation =
                reservations.findById(event.requestId())
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Reservation not found"
                                )
                        );

        if (!reservation.employeeId.equals(event.employeeId())) {
            throw new IllegalArgumentException(
                    "Reservation employee mismatch"
            );
        }

        ReservationStatus target = approved
                ? ReservationStatus.DEDUCTED
                : ReservationStatus.RELEASED;

        if (reservation.status == target) {
            return updatedEvent(reservation, balance);
        }

        if (reservation.status != ReservationStatus.RESERVED) {
            throw new IllegalStateException(
                    "Reservation is already closed"
            );
        }

        int before = balance.getAvailableDays();

        balance.reservedDays -= reservation.days;

        if (approved) {
            balance.usedDays += reservation.days;
        }

        reservation.status = target;

        recordTransaction(
                balance,
                event.requestId(),
                target.name(),
                reservation.days,
                before,
                approved
                        ? "Approved vacation days deducted"
                        : "Rejected vacation reservation released"
        );

        balances.save(balance);
        reservations.save(reservation);

        return updatedEvent(reservation, balance);
    }

    @Transactional
    public VacationBalance getBalance(Long employeeId) {

        VacationBalance balance = findForUpdate(employeeId);

        refreshAccrual(balance);

        return balances.save(balance);
    }

    @Transactional
    public List<VacationBalance> getAllBalances() {

        List<VacationBalance> result = balances.findAll()
                .stream()
                .map(b -> findForUpdate(b.employeeId))
                .toList();

        result.forEach(this::refreshAccrual);

        return balances.saveAll(result);
    }

    public List<VacationReservation> getReservations(Long employeeId) {
        return reservations.findByEmployeeId(employeeId);
    }

    public List<BalanceTransaction> getTransactions(Long employeeId) {
        return transactions
                .findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    private VacationBalance findForUpdate(Long employeeId) {

        return balances.findForUpdate(employeeId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Employee balance not found"
                        )
                );
    }

    private VacationBalanceCheckedEvent checkedEvent(
            VacationReservation reservation,
            VacationBalance balance) {

        return new VacationBalanceCheckedEvent(
                reservation.requestId,
                reservation.employeeId,
                reservation.status != ReservationStatus.REJECTED,
                reservation.endDate,
                reservation.days,
                balance.getAvailableDays(),
                reservation.reason
        );
    }

    private VacationBalanceUpdatedEvent updatedEvent(
            VacationReservation reservation,
            VacationBalance balance) {

        return new VacationBalanceUpdatedEvent(
                reservation.requestId,
                reservation.employeeId,
                reservation.status.name(),
                reservation.days,
                balance.accruedDays,
                balance.usedDays,
                balance.reservedDays,
                balance.getAvailableDays()
        );
    }

    private void recordTransaction(
            VacationBalance balance,
            Long requestId,
            String action,
            int days,
            int before,
            String description) {

        BalanceTransaction transaction = new BalanceTransaction();

        transaction.employeeId = balance.employeeId;
        transaction.requestId = requestId;
        transaction.action = action;
        transaction.days = days;
        transaction.availableBefore = before;
        transaction.availableAfter = balance.getAvailableDays();
        transaction.description = description;

        transactions.save(transaction);
    }
}
