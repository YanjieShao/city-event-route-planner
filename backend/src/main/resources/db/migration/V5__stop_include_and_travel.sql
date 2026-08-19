ALTER TABLE itinerary_stops
    ADD COLUMN travel_mode VARCHAR(20) NOT NULL DEFAULT 'WALK',
    ADD COLUMN category VARCHAR(30) NULL,
    ADD COLUMN description VARCHAR(1000) NULL,
    ADD COLUMN include_reason VARCHAR(40) NULL,
    ADD COLUMN include_detail VARCHAR(400) NULL;
