CREATE TABLE offers (
    id            UUID PRIMARY KEY,
    shop_id       UUID                     NOT NULL REFERENCES shops,
    room_id       UUID REFERENCES rooms,
    kind          VARCHAR(10)              NOT NULL CHECK (kind IN ('OPEN', 'INSTANT', 'DRAW')),
    mode          VARCHAR(10)              NOT NULL CHECK (mode IN ('DIRECT', 'QUEUED', 'DRAW')),
    category      VARCHAR(20)              NOT NULL,
    title         VARCHAR(60)              NOT NULL,
    about         VARCHAR(160)             NOT NULL,
    conditions    VARCHAR(300)             NOT NULL,
    stock         INTEGER CHECK (stock > 0),
    remaining     INTEGER CHECK (remaining >= 0),
    opens_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    closes_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    results_at    TIMESTAMP WITH TIME ZONE,
    use_until     TIMESTAMP WITH TIME ZONE NOT NULL,
    image_id      UUID REFERENCES images ON DELETE SET NULL,
    pin           INTEGER CHECK (pin > 0),
    entry_count   INTEGER,
    entry_print   CHAR(64),
    draw_seed     CHAR(64),
    drawn_at      TIMESTAMP WITH TIME ZONE,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    removed_at    TIMESTAMP WITH TIME ZONE,
    version       BIGINT                   NOT NULL,
    CHECK (closes_at > opens_at AND use_until >= closes_at),
    CHECK (remaining <= stock),
    CHECK ((kind = 'OPEN') = (stock IS NULL)),
    CHECK ((kind = 'OPEN') = (remaining IS NULL)),
    CHECK ((kind = 'DRAW') = (mode = 'DRAW')),
    CHECK ((kind = 'DRAW') = (results_at IS NOT NULL)),
    CHECK (mode <> 'QUEUED' OR kind = 'INSTANT'),
    CHECK (pin IS NULL OR room_id IS NOT NULL)
) WITH (fillfactor = 80);

CREATE INDEX offers_live ON offers (closes_at) WHERE removed_at IS NULL;
CREATE INDEX offers_by_shop ON offers (shop_id, closes_at DESC) WHERE removed_at IS NULL;
CREATE INDEX offers_by_room ON offers (room_id, closes_at) WHERE removed_at IS NULL AND room_id IS NOT NULL;
CREATE INDEX offers_to_draw ON offers (closes_at) WHERE kind = 'DRAW' AND drawn_at IS NULL AND removed_at IS NULL;
CREATE UNIQUE INDEX offers_one_per_pin ON offers (room_id, pin) WHERE pin IS NOT NULL;

CREATE TABLE claims (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    offer_id    UUID                     NOT NULL REFERENCES offers,
    user_id     UUID                     NOT NULL,
    status      VARCHAR(12)              NOT NULL
        CHECK (status IN ('RESERVED', 'REDEEMED', 'ENTERED', 'WON', 'STANDBY', 'NOT_SELECTED', 'EXPIRED', 'CANCELLED')),
    code        CHAR(8) UNIQUE,
    draw_place  INTEGER,
    confirm_by  TIMESTAMP WITH TIME ZONE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    redeemed_at TIMESTAMP WITH TIME ZONE,
    redeemed_by UUID,
    UNIQUE (offer_id, user_id),
    CHECK (status NOT IN ('RESERVED', 'REDEEMED') OR code IS NOT NULL),
    CHECK (status <> 'WON' OR confirm_by IS NOT NULL),
    CHECK ((status = 'REDEEMED') = (redeemed_at IS NOT NULL))
);

CREATE INDEX claims_by_user ON claims (user_id, id DESC);
CREATE INDEX claims_by_offer ON claims (offer_id, status, draw_place);
CREATE INDEX claims_to_confirm ON claims (confirm_by) WHERE status = 'WON';
CREATE INDEX claims_by_visit ON claims (redeemed_at) WHERE status = 'REDEEMED';
CREATE INDEX claims_by_time ON claims USING brin (created_at);
