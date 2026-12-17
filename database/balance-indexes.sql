CREATE INDEX IF NOT EXISTS idx_reservation_employee
ON vacation_reservations(employee_id);

CREATE INDEX IF NOT EXISTS idx_transaction_employee
ON balance_transactions(employee_id);
