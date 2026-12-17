CREATE INDEX IF NOT EXISTS idx_absence_employee
ON absence_entries(employee_id);

CREATE INDEX IF NOT EXISTS idx_absence_dates
ON absence_entries(start_date, end_date);
