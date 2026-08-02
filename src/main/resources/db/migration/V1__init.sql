CREATE TABLE users (
    username VARCHAR(255) PRIMARY KEY,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE refresh_tokens (
    token      VARCHAR(255) PRIMARY KEY,
    username   VARCHAR(255) NOT NULL REFERENCES users (username),
    family_id  VARCHAR(36)  NOT NULL,
    expires_at TIMESTAMPTZ  NOT NULL,
    revoked    BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_refresh_tokens_family_id ON refresh_tokens (family_id);
CREATE INDEX idx_refresh_tokens_username ON refresh_tokens (username);
CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens (expires_at);
