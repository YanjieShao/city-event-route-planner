ALTER TABLE users
    ADD COLUMN phone VARCHAR(32) NULL;

CREATE TABLE disruptions (
    id                  BIGINT        NOT NULL AUTO_INCREMENT,
    public_key          VARCHAR(64)   NOT NULL,
    type                VARCHAR(32)   NOT NULL,
    area                VARCHAR(40)   NULL,
    title               VARCHAR(200)  NOT NULL,
    detail              VARCHAR(500)  NOT NULL,
    extra_walk_minutes  INT           NOT NULL,
    starts_at           DATETIME(6)   NOT NULL,
    ends_at             DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_disruptions_key (public_key)
) ENGINE = InnoDB;

CREATE TABLE notifications (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    user_id         BIGINT        NOT NULL,
    itinerary_id    BIGINT        NULL,
    disruption_id   BIGINT        NULL,
    type            VARCHAR(40)   NOT NULL,
    channel         VARCHAR(20)   NOT NULL,
    title           VARCHAR(200)  NOT NULL,
    body            TEXT          NOT NULL,
    payload_json    TEXT          NULL,
    generated_by    VARCHAR(20)   NOT NULL,
    dedupe_key      VARCHAR(160)  NOT NULL,
    read_at         DATETIME(6)   NULL,
    created_at      DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_notifications_dedupe (dedupe_key),
    KEY idx_notifications_user (user_id, created_at),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_notifications_itinerary FOREIGN KEY (itinerary_id) REFERENCES itineraries (id) ON DELETE SET NULL,
    CONSTRAINT fk_notifications_disruption FOREIGN KEY (disruption_id) REFERENCES disruptions (id)
) ENGINE = InnoDB;
