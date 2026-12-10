CREATE TABLE movies
(
    id               UUID PRIMARY KEY,
    title            VARCHAR(100) NOT NULL UNIQUg,
    description      TEXT,
    duration_minutes INTEGER      NOT NULL,
    genre            VARCHAR(25)  NOT NULL,
    age_rating       VARCHAR(5)   NOT NULL CHECK ( age_rating in ('G', 'PG', 'PG_13', 'R', 'NC_17') ),
    release_date     DATE         NOT NULL,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);