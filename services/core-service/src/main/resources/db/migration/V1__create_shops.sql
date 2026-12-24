CREATE TABLE shops (
    id          UUID PRIMARY KEY,
    owner_id    UUID                     NOT NULL,
    name        VARCHAR(60)              NOT NULL,
    about       VARCHAR(300)             NOT NULL,
    place       VARCHAR(120)             NOT NULL,
    phone       VARCHAR(16)              NOT NULL,
    status      VARCHAR(20)              NOT NULL
        CHECK (status IN ('PENDING', 'APPROVED', 'REFUSED', 'SUSPENDED', 'DELETED')),
    review_note VARCHAR(300),
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    version     BIGINT                   NOT NULL
);

CREATE UNIQUE INDEX shops_one_per_owner ON shops (owner_id) WHERE status <> 'DELETED';
CREATE INDEX shops_by_status ON shops (status, created_at);

CREATE TABLE admin_actions (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    admin_id   UUID                     NOT NULL,
    action     VARCHAR(40)              NOT NULL,
    target_id  UUID                     NOT NULL,
    note       VARCHAR(300),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
