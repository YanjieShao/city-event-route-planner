ALTER TABLE places
    ADD COLUMN city VARCHAR(32) NOT NULL DEFAULT 'DUBLIN' AFTER id;

ALTER TABLE places
    DROP INDEX uk_places_name;

ALTER TABLE places
    ADD UNIQUE KEY uk_places_city_name (city, name);

ALTER TABLE event_occurrences
    ADD COLUMN city VARCHAR(32) NOT NULL DEFAULT 'DUBLIN' AFTER id;

ALTER TABLE itineraries
    ADD COLUMN city VARCHAR(32) NOT NULL DEFAULT 'DUBLIN' AFTER user_id,
    ADD COLUMN day_count INT NOT NULL DEFAULT 1 AFTER latest_return_at;

ALTER TABLE itinerary_stops
    ADD COLUMN day_index INT NOT NULL DEFAULT 0 AFTER itinerary_id;

ALTER TABLE itinerary_skips
    ADD COLUMN category VARCHAR(40) NULL AFTER name;

ALTER TABLE disruptions
    ADD COLUMN city VARCHAR(32) NOT NULL DEFAULT 'DUBLIN' AFTER public_key;
