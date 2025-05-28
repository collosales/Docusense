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

-- Insert default admin user (only if it doesn't already exist)
MERGE INTO USERS (
    id,
    admin,
    company_role,
    dept,
    email,
    first_name,
    hash_password,
    is_verified,
    office_location,
    phone_number,
    surname,
    verification_token
    ) KEY (id) VALUES (
    1,
    true,
    'System Administrator',
    'LEGAL',
    'admin@docusense.com',
    'System',
    '$2a$12$zp.zeKfR3kXEvgFK2SLWK.1hNf1C3bw.45YbJI.57QB7bQt0qHJ/S',
    true,
    'Head Office',
    '+1234567890',
    'Administrator',
    'eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyQHMiLCJpYXQiOjE3NDczMTk2NzUsImV4cCI6MTc0NzQwNjA3NX0.nUeEgUT_gKjlDXPo8b9hU9KZRML77Fvd5jbRHhU_COMPLETE_TOKEN_HERE'
    );