ALTER TABLE outbox
    ALTER COLUMN payload TYPE BYTEA USING convert_to(payload, 'UTF8');
