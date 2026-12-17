CREATE INDEX IF NOT EXISTS idx_app_employee
ON vacation_applications(employee_id);

CREATE INDEX IF NOT EXISTS idx_app_approver
ON vacation_applications(current_approver_id);

CREATE INDEX IF NOT EXISTS idx_app_status
ON vacation_applications(status);

CREATE INDEX IF NOT EXISTS idx_history_request
ON approval_history(request_id);
