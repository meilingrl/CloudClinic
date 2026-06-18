ALTER TABLE notification_record
    ADD COLUMN source_event_type VARCHAR(128) NULL;

ALTER TABLE notification_record
    ADD COLUMN source_action_id VARCHAR(128) NULL;

ALTER TABLE notification_record
    ADD COLUMN notification_type VARCHAR(64) NULL;

UPDATE notification_record
SET notification_type = COALESCE(NULLIF(business_type, ''), 'GENERAL')
WHERE notification_type IS NULL;

ALTER TABLE notification_record
    MODIFY notification_type VARCHAR(64) NOT NULL;
