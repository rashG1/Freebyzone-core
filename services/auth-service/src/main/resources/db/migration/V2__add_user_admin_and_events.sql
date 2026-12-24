ALTER TABLE users
    ALTER COLUMN phone DROP NOT NULL,
    ALTER COLUMN password_hash DROP NOT NULL,
    DROP CONSTRAINT users_status_check,
    ADD CONSTRAINT users_status_check CHECK (status IN ('ACTIVE', 'SUSPENDED', 'DELETED')),
    ADD CONSTRAINT users_login_check CHECK (
        (status = 'DELETED') = (phone IS NULL) AND (status = 'DELETED') = (password_hash IS NULL));

CREATE INDEX idx_users_created ON users (created_at, id);

CREATE TABLE admin_actions (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    admin_id   UUID                     NOT NULL,
    action     VARCHAR(40)              NOT NULL,
    target_id  UUID                     NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE outbox (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id   UUID                     NOT NULL,
    type       VARCHAR(40)              NOT NULL,
    body       TEXT                     NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
