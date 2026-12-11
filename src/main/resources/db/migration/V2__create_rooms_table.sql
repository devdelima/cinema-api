CREATE TABLE rooms
(
    id         UUID ORIMARY KEY,
    name       VARCHAR(100) NOT NULL UNIQUE,
    capacity   INTEGER      NOT NULL CHECK ( capacity > 0 ),
    type       VARCHAR(10)  NOT NULL CHECK ( type in ('STANDART', 'THREE_D', 'IMAX', 'VIP')),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);