-- Ticketmaster local seed data.
-- This script is idempotent and is intended to run after Hibernate creates tables.

BEGIN;

INSERT INTO users (id, full_name, email, phone_number, password, role)
VALUES
    ('user-damian-0001', 'Damian Kumar', 'damiankumar2000@gmail.com', '+1-555-0100', 'Damian2000#', 'CLIENT'),
    ('org-live-0001', 'Ava Chen', 'ava.organizer@ticketmaster.local', '+1-555-0201', 'Organizer100#', 'ORGANIZER'),
    ('org-live-0002', 'Marcus Rivera', 'marcus.organizer@ticketmaster.local', '+1-555-0202', 'Organizer200#', 'ORGANIZER'),
    ('admin-local-001', 'Local Admin', 'admin@ticketmaster.local', '+1-555-0300', 'Admin100#', 'ADMIN')
ON CONFLICT (id) DO UPDATE SET
    full_name = EXCLUDED.full_name,
    email = EXCLUDED.email,
    phone_number = EXCLUDED.phone_number,
    password = EXCLUDED.password,
    role = EXCLUDED.role;

INSERT INTO venues (id, name, address, seat_map_json)
VALUES
    (
        'venue-msg-0001',
        'Madison Square Garden',
        '4 Pennsylvania Plaza, New York, NY',
        '{"sections":[{"name":"Floor","rows":2,"seatsPerRow":4},{"name":"Lower Bowl","rows":2,"seatsPerRow":4}]}'::jsonb
    ),
    (
        'venue-bowl-0002',
        'Hollywood Bowl',
        '2301 Highland Ave, Los Angeles, CA',
        '{"sections":[{"name":"Pool Circle","rows":2,"seatsPerRow":4},{"name":"Terrace","rows":2,"seatsPerRow":4}]}'::jsonb
    ),
    (
        'venue-fillmore-3',
        'The Fillmore',
        '1805 Geary Blvd, San Francisco, CA',
        '{"sections":[{"name":"Main","rows":2,"seatsPerRow":4},{"name":"Balcony","rows":2,"seatsPerRow":4}]}'::jsonb
    )
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name,
    address = EXCLUDED.address,
    seat_map_json = EXCLUDED.seat_map_json;

INSERT INTO seats (id, venue_id, section, row_name, seat_number, seat_type)
VALUES
    ('seat-msg-fl-a-1', 'venue-msg-0001', 'Floor', 'A', '1', 'STANDARD'),
    ('seat-msg-fl-a-2', 'venue-msg-0001', 'Floor', 'A', '2', 'STANDARD'),
    ('seat-msg-fl-a-3', 'venue-msg-0001', 'Floor', 'A', '3', 'STANDARD'),
    ('seat-msg-fl-a-4', 'venue-msg-0001', 'Floor', 'A', '4', 'STANDARD'),
    ('seat-msg-lb-b-1', 'venue-msg-0001', 'Lower Bowl', 'B', '1', 'STANDARD'),
    ('seat-msg-lb-b-2', 'venue-msg-0001', 'Lower Bowl', 'B', '2', 'STANDARD'),
    ('seat-msg-lb-b-3', 'venue-msg-0001', 'Lower Bowl', 'B', '3', 'STANDARD'),
    ('seat-msg-lb-b-4', 'venue-msg-0001', 'Lower Bowl', 'B', '4', 'STANDARD'),
    ('seat-bowl-pc-a-1', 'venue-bowl-0002', 'Pool Circle', 'A', '1', 'PREMIUM'),
    ('seat-bowl-pc-a-2', 'venue-bowl-0002', 'Pool Circle', 'A', '2', 'PREMIUM'),
    ('seat-bowl-pc-a-3', 'venue-bowl-0002', 'Pool Circle', 'A', '3', 'PREMIUM'),
    ('seat-bowl-pc-a-4', 'venue-bowl-0002', 'Pool Circle', 'A', '4', 'PREMIUM'),
    ('seat-bowl-tr-b-1', 'venue-bowl-0002', 'Terrace', 'B', '1', 'STANDARD'),
    ('seat-bowl-tr-b-2', 'venue-bowl-0002', 'Terrace', 'B', '2', 'STANDARD'),
    ('seat-bowl-tr-b-3', 'venue-bowl-0002', 'Terrace', 'B', '3', 'STANDARD'),
    ('seat-bowl-tr-b-4', 'venue-bowl-0002', 'Terrace', 'B', '4', 'STANDARD'),
    ('seat-fill-main-a-1', 'venue-fillmore-3', 'Main', 'A', '1', 'STANDARD'),
    ('seat-fill-main-a-2', 'venue-fillmore-3', 'Main', 'A', '2', 'STANDARD'),
    ('seat-fill-main-a-3', 'venue-fillmore-3', 'Main', 'A', '3', 'STANDARD'),
    ('seat-fill-main-a-4', 'venue-fillmore-3', 'Main', 'A', '4', 'STANDARD'),
    ('seat-fill-bal-b-1', 'venue-fillmore-3', 'Balcony', 'B', '1', 'PREMIUM'),
    ('seat-fill-bal-b-2', 'venue-fillmore-3', 'Balcony', 'B', '2', 'PREMIUM'),
    ('seat-fill-bal-b-3', 'venue-fillmore-3', 'Balcony', 'B', '3', 'PREMIUM'),
    ('seat-fill-bal-b-4', 'venue-fillmore-3', 'Balcony', 'B', '4', 'PREMIUM')
ON CONFLICT (id) DO UPDATE SET
    venue_id = EXCLUDED.venue_id,
    section = EXCLUDED.section,
    row_name = EXCLUDED.row_name,
    seat_number = EXCLUDED.seat_number,
    seat_type = EXCLUDED.seat_type;

INSERT INTO performers (id, name, description, image_url)
VALUES
    ('performer-midnight', 'The Midnight', 'Synthwave band known for cinematic saxophone-led live shows.', 'https://images.unsplash.com/photo-1501386761578-eac5c94b800a?auto=format&fit=crop&w=1200&q=80'),
    ('performer-mitski', 'Mitski', 'Singer-songwriter blending indie rock, art pop, and theatrical arrangements.', 'https://images.unsplash.com/photo-1506157786151-b8491531f063?auto=format&fit=crop&w=1200&q=80'),
    ('performer-khruangbin', 'Khruangbin', 'Houston trio mixing psychedelic funk, soul, surf, and global grooves.', 'https://images.unsplash.com/photo-1516280440614-37939bbacd81?auto=format&fit=crop&w=1200&q=80'),
    ('performer-comedy', 'Ali Wong', 'Stand-up comedy night with sharp observational sets.', 'https://images.unsplash.com/photo-1527224857830-43a7acc85260?auto=format&fit=crop&w=1200&q=80')
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name,
    description = EXCLUDED.description,
    image_url = EXCLUDED.image_url;

INSERT INTO events (id, event_name, event_description, start_date, end_date, venue_id, performer_id, organizer_id)
VALUES
    ('event-midnight-001', 'The Midnight: Neon Skyline Tour', 'A synthwave performance with immersive lighting and late-night city visuals.', '2026-07-18 20:00:00', '2026-07-18 22:30:00', 'venue-msg-0001', 'performer-midnight', 'org-live-0001'),
    ('event-mitski-002', 'Mitski Live', 'An intimate evening of indie rock, art pop, and carefully staged storytelling.', '2026-08-02 19:30:00', '2026-08-02 21:45:00', 'venue-bowl-0002', 'performer-mitski', 'org-live-0002'),
    ('event-khruang-003', 'Khruangbin Summer Session', 'Psychedelic funk and soul grooves built for a warm outdoor night.', '2026-08-15 19:00:00', '2026-08-15 21:30:00', 'venue-bowl-0002', 'performer-khruangbin', 'org-live-0001'),
    ('event-comedy-004', 'Ali Wong: Live Comedy Night', 'A sharp stand-up set for one night only.', '2026-10-11 20:00:00', '2026-10-11 21:45:00', 'venue-fillmore-3', 'performer-comedy', 'org-live-0002')
ON CONFLICT (id) DO UPDATE SET
    event_name = EXCLUDED.event_name,
    event_description = EXCLUDED.event_description,
    start_date = EXCLUDED.start_date,
    end_date = EXCLUDED.end_date,
    venue_id = EXCLUDED.venue_id,
    performer_id = EXCLUDED.performer_id,
    organizer_id = EXCLUDED.organizer_id;

INSERT INTO tickets (id, event_id, seat_id, price, status, user_id, reservation_id, version)
SELECT
    'ticket-' || e.id || '-' || s.id,
    e.id,
    s.id,
    CASE WHEN s.seat_type = 'PREMIUM' THEN 1850.00 ELSE 1250.00 END,
    'AVAILABLE',
    NULL,
    NULL,
    0
FROM events e
JOIN seats s ON s.venue_id = e.venue_id
WHERE e.id IN ('event-midnight-001', 'event-mitski-002', 'event-khruang-003', 'event-comedy-004')
ON CONFLICT (event_id, seat_id) DO UPDATE SET
    price = EXCLUDED.price,
    status = CASE WHEN tickets.status = 'BOOKED' THEN tickets.status ELSE EXCLUDED.status END;

COMMIT;
