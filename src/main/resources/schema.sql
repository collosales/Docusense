CREATE TABLE IF NOT EXISTS USERS
(
    id
    BIGINT
    AUTO_INCREMENT
    PRIMARY
    KEY,
    email
    VARCHAR
(
    255
) NOT NULL UNIQUE,
    first_name VARCHAR
(
    255
),
    surname VARCHAR
(
    255
),
    phone_number VARCHAR
(
    255
),
    office_location VARCHAR
(
    255
),
    dept VARCHAR
(
    50
) NOT NULL CHECK
(
    dept
    IN
(
    'SALES',
    'MARKETING',
    'HR',
    'IT',
    'FINANCIAL',
    'LEGAL',
    'LOGISTICS',
    'TECHNICAL'
)),
    company_role VARCHAR
(
    255
),
    hash_password VARCHAR
(
    255
) NOT NULL,
    admin BOOLEAN DEFAULT FALSE,
    is_verified BOOLEAN DEFAULT FALSE,
    verification_token VARCHAR
(
    255
)
    );