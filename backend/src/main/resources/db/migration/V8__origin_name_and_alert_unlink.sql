ALTER TABLE itineraries
    ADD COLUMN origin_name VARCHAR(200) NULL;

ALTER TABLE notifications
    DROP FOREIGN KEY fk_notifications_itinerary;

ALTER TABLE notifications
    ADD CONSTRAINT fk_notifications_itinerary
        FOREIGN KEY (itinerary_id) REFERENCES itineraries (id) ON DELETE SET NULL;
