CREATE TABLE users (
    id            UUID PRIMARY KEY,
    phone         VARCHAR(16)  NOT NULL UNIQUE,
    name          VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status        VARCHAR(20)  NOT NULL CHECK (status IN ('ACTIVE', 'SUSPENDED')),
    created_at    TIMESTAMP WITH TIME ZONE  NOT NULL
);

CREATE TABLE user_roles (
    user_id UUID        NOT NULL REFERENCES users (id),
    role    VARCHAR(20) NOT NULL CHECK (role IN ('CUSTOMER', 'SHOP_OWNER', 'SHOP_STAFF', 'ADMIN')),
    PRIMARY KEY (user_id, role)
);

CREATE TABLE phone_codes (
    phone      VARCHAR(16)  PRIMARY KEY,
    code_hash  VARCHAR(255) NOT NULL,
    attempts   INTEGER      NOT NULL,
    sent_at    TIMESTAMP WITH TIME ZONE  NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE  NOT NULL
);

CREATE TABLE login_sessions (
    id         UUID PRIMARY KEY,
    user_id    UUID        NOT NULL REFERENCES users (id),
    token_hash VARCHAR(64) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_login_sessions_user ON login_sessions (user_id);
