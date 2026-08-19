ALTER TABLE event_occurrences
    ADD COLUMN series_ends_at DATETIME(6) NULL;

ALTER TABLE notifications
    DROP FOREIGN KEY fk_notifications_itinerary;

ALTER TABLE notifications
    ADD CONSTRAINT fk_notifications_itinerary
        FOREIGN KEY (itinerary_id) REFERENCES itineraries (id) ON DELETE CASCADE;
