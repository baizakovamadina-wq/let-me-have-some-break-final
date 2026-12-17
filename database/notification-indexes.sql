CREATE INDEX IF NOT EXISTS idx_notification_recipient_read
ON notifications(recipient_id, is_read);
