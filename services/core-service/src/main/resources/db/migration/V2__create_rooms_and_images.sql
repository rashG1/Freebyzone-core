CREATE TABLE rooms (
    id             UUID PRIMARY KEY,
    shop_id        UUID                     NOT NULL REFERENCES shops,
    link           VARCHAR(40)              NOT NULL,
    name           VARCHAR(60)              NOT NULL,
    about          VARCHAR(500)             NOT NULL,
    color          VARCHAR(20)              NOT NULL,
    banner_id      UUID,
    plan           VARCHAR(30),
    requested_plan VARCHAR(30),
    plan_ends_at   TIMESTAMP WITH TIME ZONE,
    status         VARCHAR(20)              NOT NULL
        CHECK (status IN ('PENDING', 'ACTIVE', 'REFUSED', 'SUSPENDED', 'DELETED')),
    review_note    VARCHAR(300),
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    version        BIGINT                   NOT NULL,
    CHECK (status <> 'ACTIVE' OR (plan IS NOT NULL AND plan_ends_at IS NOT NULL))
);

CREATE UNIQUE INDEX rooms_one_per_link ON rooms (link) WHERE status <> 'DELETED';
CREATE INDEX rooms_by_shop ON rooms (shop_id) WHERE status <> 'DELETED';
CREATE INDEX rooms_waiting ON rooms (updated_at) WHERE requested_plan IS NOT NULL;
CREATE INDEX rooms_open ON rooms (plan_ends_at) WHERE status = 'ACTIVE';

CREATE TABLE images (
    id         UUID PRIMARY KEY,
    room_id    UUID                     NOT NULL REFERENCES rooms,
    content    BYTEA                    NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX images_by_room ON images (room_id, created_at);

ALTER TABLE rooms
    ADD FOREIGN KEY (banner_id) REFERENCES images ON DELETE SET NULL;
