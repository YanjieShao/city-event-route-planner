-- City Event Route Planner. Timestamps are UTC; Dublin local time is derived at the edges.

CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    display_name  VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    created_at    DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
) ENGINE = InnoDB;

CREATE TABLE places (
    id             BIGINT         NOT NULL AUTO_INCREMENT,
    name           VARCHAR(200)   NOT NULL,
    category       VARCHAR(40)    NOT NULL,
    area           VARCHAR(40)    NOT NULL,
    lat            DOUBLE         NOT NULL,
    lng            DOUBLE         NOT NULL,
    description    VARCHAR(1000)  NOT NULL,
    admission_eur  DECIMAL(8, 2)  NULL,
    free           BIT(1)         NOT NULL,
    stay_minutes   INT            NOT NULL,
    priority       INT            NOT NULL,
    osm_id         VARCHAR(32)    NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_places_name (name),
    KEY idx_places_category (category),
    KEY idx_places_area (area),
    KEY idx_places_osm (osm_id)
) ENGINE = InnoDB;

CREATE TABLE place_opening_hours (
    place_id     BIGINT  NOT NULL,
    day_of_week  TINYINT NOT NULL,
    opens_at     TIME    NOT NULL,
    closes_at    TIME    NOT NULL,
    PRIMARY KEY (place_id, day_of_week),
    CONSTRAINT fk_hours_place FOREIGN KEY (place_id) REFERENCES places (id)
) ENGINE = InnoDB;

CREATE TABLE event_occurrences (
    id             BIGINT         NOT NULL AUTO_INCREMENT,
    place_id       BIGINT         NULL,
    name           VARCHAR(200)   NOT NULL,
    category       VARCHAR(40)    NOT NULL,
    area           VARCHAR(40)    NOT NULL,
    lat            DOUBLE         NOT NULL,
    lng            DOUBLE         NOT NULL,
    starts_at      DATETIME(6)    NOT NULL,
    ends_at        DATETIME(6)    NOT NULL,
    stay_minutes   INT            NOT NULL,
    admission_eur  DECIMAL(8, 2)  NULL,
    free           BIT(1)         NOT NULL,
    description    VARCHAR(1000)  NOT NULL,
    priority       INT            NOT NULL,
    PRIMARY KEY (id),
    KEY idx_events_starts (starts_at),
    KEY idx_events_category (category),
    CONSTRAINT fk_events_place FOREIGN KEY (place_id) REFERENCES places (id)
) ENGINE = InnoDB;

CREATE TABLE itineraries (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    user_id           BIGINT        NOT NULL,
    title             VARCHAR(200)  NOT NULL,
    status            VARCHAR(20)   NOT NULL,
    origin_lat        DOUBLE        NOT NULL,
    origin_lng        DOUBLE        NOT NULL,
    start_at          DATETIME(6)   NOT NULL,
    latest_return_at  DATETIME(6)   NOT NULL,
    score             INT           NOT NULL,
    walk_minutes      INT           NOT NULL,
    explanation       TEXT          NULL,
    generated_by      VARCHAR(20)   NULL,
    created_at        DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    KEY idx_itineraries_user (user_id, created_at),
    CONSTRAINT fk_itineraries_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB;

CREATE TABLE itinerary_stops (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    itinerary_id   BIGINT        NOT NULL,
    seq            INT           NOT NULL,
    candidate_id   VARCHAR(40)   NOT NULL,
    name           VARCHAR(200)  NOT NULL,
    lat            DOUBLE        NOT NULL,
    lng            DOUBLE        NOT NULL,
    arrive_at      DATETIME(6)   NOT NULL,
    depart_at      DATETIME(6)   NOT NULL,
    walk_minutes   INT           NOT NULL,
    wait_minutes   INT           NOT NULL,
    stay_minutes   INT           NOT NULL,
    PRIMARY KEY (id),
    KEY idx_stops_itinerary (itinerary_id, seq),
    CONSTRAINT fk_stops_itinerary FOREIGN KEY (itinerary_id) REFERENCES itineraries (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE itinerary_skips (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    itinerary_id   BIGINT        NOT NULL,
    candidate_id   VARCHAR(40)   NOT NULL,
    name           VARCHAR(200)  NOT NULL,
    reason         VARCHAR(40)   NOT NULL,
    detail         VARCHAR(500)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_skips_itinerary (itinerary_id),
    CONSTRAINT fk_skips_itinerary FOREIGN KEY (itinerary_id) REFERENCES itineraries (id) ON DELETE CASCADE
) ENGINE = InnoDB;
