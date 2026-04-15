CREATE TABLE users (
id           BIGINT          NOT NULL AUTO_INCREMENT,
name         VARCHAR(100)    NOT NULL,
email        VARCHAR(150)    NOT NULL,
password_hash VARCHAR(255)   NOT NULL,
role         VARCHAR(20)     NOT NULL,
active       BOOLEAN         NOT NULL DEFAULT TRUE,
created_at   DATETIME(6)     NOT NULL,
updated_at   DATETIME(6)     NOT NULL,

PRIMARY KEY (id),
UNIQUE KEY uk_users_email (email),
INDEX idx_users_email (email)
);