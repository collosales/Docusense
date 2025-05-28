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

CREATE TABLE IF NOT EXISTS NOTIFICATIONS (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipient_id BIGINT NOT NULL,
    message VARCHAR(255) NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    document_id BIGINT,
    CONSTRAINT fk_recipient FOREIGN KEY (recipient_id) REFERENCES USERS(id),
    CONSTRAINT fk_document FOREIGN KEY (document_id) REFERENCES DOCUMENT(id)
    );