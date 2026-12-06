DO $$
DECLARE
    constraint_name TEXT;
BEGIN
    FOR constraint_name IN
        SELECT conname
        FROM pg_constraint
        WHERE conrelid = 'tuition'::regclass
          AND contype = 'c'
          AND pg_get_constraintdef(oid) ILIKE '%status%'
    LOOP
        EXECUTE format('ALTER TABLE tuition DROP CONSTRAINT %I', constraint_name);
    END LOOP;
END $$;

UPDATE tuition SET status = 'PARTIAL' WHERE status = 'PARTIALLY_PAID';

ALTER TABLE tuition
    ADD CONSTRAINT tuition_status_check CHECK (status IN ('UNPAID', 'PARTIAL', 'PAID'));

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conrelid = 'tuition'::regclass
          AND conname = 'tuition_amounts_check'
    ) THEN
        ALTER TABLE tuition
            ADD CONSTRAINT tuition_amounts_check CHECK (
                tuition_amount >= 0 AND paid_amount >= 0 AND paid_amount <= tuition_amount
            );
    END IF;
END $$;
