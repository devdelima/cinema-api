CREATE TABLE rooms
(
    id         UUID PRIMARY KEY,
    name       VARCHAR(100) NOT NULL UNIQUE,
    capacity   INTEGER      NOT NULL CHECK ( capacity > 0 ),
    type       VARCHAR(10)  NOT NULL CHECK ( type in ('STANDARD', 'THREE_D', 'IMAX', 'VIP')),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);