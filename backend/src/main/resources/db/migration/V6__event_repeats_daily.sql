ALTER TABLE event_occurrences
    ADD COLUMN repeats_daily BOOLEAN NOT NULL DEFAULT FALSE;
