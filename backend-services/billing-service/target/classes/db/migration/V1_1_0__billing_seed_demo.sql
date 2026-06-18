INSERT INTO charge_bill (
    id, bill_no, business_type, business_id, patient_id, total_amount, paid_amount,
    refunded_amount, status, source_service, created_at, updated_at, version
) VALUES (
    1, 'BILLDEMO0001', 'REGISTRATION', 1, 1, 20.00, 0.00,
    0.00, 'UNPAID', 'registration-service', NOW(), NOW(), 0
);

INSERT INTO charge_item (
    id, charge_bill_id, item_name, unit_price, quantity, amount, business_source,
    refundable, created_at, updated_at, version
) VALUES (
    1, 1, '演示挂号费', 20.00, 1.00, 20.00, 'REGISTRATION',
    true, NOW(), NOW(), 0
);
