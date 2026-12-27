BEGIN;

INSERT INTO candidate (
    first_name,
    last_name,
    email,
    phone,
    location,
    status
)
SELECT
    'DummyFirst' || lpad(candidate_number::text, 7, '0'),
    'DummyLast' || lpad(candidate_number::text, 7, '0'),
    'dummy' || lpad(candidate_number::text, 7, '0') || '-' || gen_random_uuid()::text || '@example.test',
    '555' || lpad(candidate_number::text, 7, '0'),
    'Unspecified',
    'NEW'
FROM generate_series(1, 1000000) AS candidate_number;

COMMIT;
