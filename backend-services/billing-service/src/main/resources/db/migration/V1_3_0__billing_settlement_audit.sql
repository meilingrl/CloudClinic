ALTER TABLE invoice_record
    ADD COLUMN invoice_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00;

ALTER TABLE settlement_record
    ADD COLUMN total_manual_closed_refund_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00;
ALTER TABLE settlement_record
    ADD COLUMN total_invoice_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00;
ALTER TABLE settlement_record
    ADD COLUMN adjustment_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00;
ALTER TABLE settlement_record
    ADD COLUMN manual_closed_refund_count INT NOT NULL DEFAULT 0;
ALTER TABLE settlement_record
    ADD COLUMN adjustment_confirmed_at DATETIME;
ALTER TABLE settlement_record
    ADD COLUMN adjustment_confirmed_by VARCHAR(64);
ALTER TABLE settlement_record
    ADD COLUMN adjustment_reason VARCHAR(512);
ALTER TABLE settlement_record
    ADD COLUMN exported_at DATETIME;
ALTER TABLE settlement_record
    ADD COLUMN exported_by VARCHAR(64);
ALTER TABLE settlement_record
    ADD COLUMN export_format VARCHAR(32);
ALTER TABLE settlement_record
    ADD COLUMN export_count INT NOT NULL DEFAULT 0;

CREATE INDEX idx_invoice_issued ON invoice_record (status, issued_at);
CREATE INDEX idx_refund_closed ON refund_record (status, closed_at);
