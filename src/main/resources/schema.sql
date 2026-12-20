CREATE TABLE IF NOT EXISTS users (
    id       SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    coins    INT NOT NULL DEFAULT 20,
    elo      INT NOT NULL DEFAULT 100,
    wins     INT NOT NULL DEFAULT 0,
    losses   INT NOT NULL DEFAULT 0,
    draws    INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS packages (
    id         SERIAL PRIMARY KEY,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS cards (
    id         VARCHAR(100) PRIMARY KEY,
    name       VARCHAR(50) NOT NULL,
    damage     DOUBLE PRECISION NOT NULL,
    package_id INT REFERENCES packages(id),
    owner_id   INT REFERENCES users(id),
    in_deck    BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS trading_deals (
    id             VARCHAR(100) PRIMARY KEY,
    card_id        VARCHAR(100) NOT NULL UNIQUE REFERENCES cards(id),
    owner_id       INT NOT NULL REFERENCES users(id),
    required_type  VARCHAR(10) NOT NULL,
    minimum_damage DOUBLE PRECISION NOT NULL
);

CREATE TABLE IF NOT EXISTS battles (
    id        SERIAL PRIMARY KEY,
    player1   VARCHAR(50) NOT NULL,
    player2   VARCHAR(50) NOT NULL,
    winner    VARCHAR(50),
    rounds    INT NOT NULL,
    log       TEXT NOT NULL,
    played_at TIMESTAMP NOT NULL DEFAULT now()
);
