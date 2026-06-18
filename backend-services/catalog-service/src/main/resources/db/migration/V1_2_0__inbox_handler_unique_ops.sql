ALTER TABLE inbox_event DROP INDEX uk_inbox_event_event_id;
ALTER TABLE inbox_event ADD CONSTRAINT uk_inbox_event_event_handler UNIQUE (event_id, handler_name);
