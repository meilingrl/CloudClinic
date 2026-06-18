ALTER TABLE prescription
    ADD COLUMN manual_override_reason VARCHAR(1000);

ALTER TABLE prescription
    ADD COLUMN approval_reference VARCHAR(128);
