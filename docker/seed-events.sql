 -- Ticketmaster local seed data for the event service.
--
-- Run after the Spring Boot service has started at least once with
-- SPRING_JPA_HIBERNATE_DDL_AUTO=update, so Hibernate has created the tables.
--
-- Example:
--   docker exec -i tm-postgres psql -U ticketmaster -d ticketmaster < docker/seed-events.sql

BEGIN;

INSERT INTO venues (id, name, address, seat_map_json)
VALUES
    (
        '11111111-1111-1111-1111-111111111111',
        'Madison Square Garden',
        '4 Pennsylvania Plaza, New York, NY',
        '{
          "sections": [
            {"name": "Floor", "rows": 20, "seatsPerRow": 30},
            {"name": "100 Level", "rows": 24, "seatsPerRow": 26},
            {"name": "200 Level", "rows": 28, "seatsPerRow": 24}
          ]
        }'::jsonb
    ),
    (
        '22222222-2222-2222-2222-222222222222',
        'United Center',
        '1901 W Madison St, Chicago, IL',
        '{
          "sections": [
            {"name": "Pit", "rows": 10, "seatsPerRow": 35},
            {"name": "Lower Bowl", "rows": 26, "seatsPerRow": 28},
            {"name": "Upper Bowl", "rows": 30, "seatsPerRow": 24}
          ]
        }'::jsonb
    ),
    (
        '33333333-3333-3333-3333-333333333333',
        'Hollywood Bowl',
        '2301 Highland Ave, Los Angeles, CA',
        '{
          "sections": [
            {"name": "Pool Circle", "rows": 7, "seatsPerRow": 18},
            {"name": "Garden Boxes", "rows": 12, "seatsPerRow": 20},
            {"name": "Terrace Boxes", "rows": 18, "seatsPerRow": 22}
          ]
        }'::jsonb
    ),
    (
        '44444444-4444-4444-4444-444444444444',
        'Moody Center',
        '2001 Robert Dedman Dr, Austin, TX',
        '{
          "sections": [
            {"name": "Floor", "rows": 16, "seatsPerRow": 32},
            {"name": "Lower Level", "rows": 22, "seatsPerRow": 26},
            {"name": "Balcony", "rows": 18, "seatsPerRow": 24}
          ]
        }'::jsonb
    ),
    (
        '55555555-5555-5555-5555-555555555555',
        'The Fillmore',
        '1805 Geary Blvd, San Francisco, CA',
        '{
          "sections": [
            {"name": "General Admission", "rows": 1, "seatsPerRow": 900},
            {"name": "Balcony", "rows": 8, "seatsPerRow": 40}
          ]
        }'::jsonb
    )
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name,
    address = EXCLUDED.address,
    seat_map_json = EXCLUDED.seat_map_json;

INSERT INTO performers (id, name, description, image_url)
VALUES
    (
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
        'The Midnight',
        'Synthwave band known for cinematic saxophone-led live shows.',
        'https://images.example.com/performers/the-midnight.jpg'
    ),
    (
        'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
        'Mitski',
        'Singer-songwriter blending indie rock, art pop, and theatrical arrangements.',
        'https://images.example.com/performers/mitski.jpg'
    ),
    (
        'cccccccc-cccc-cccc-cccc-cccccccccccc',
        'Khruangbin',
        'Houston trio mixing psychedelic funk, soul, surf, and global grooves.',
        'https://images.example.com/performers/khruangbin.jpg'
    ),
    (
        'dddddddd-dddd-dddd-dddd-dddddddddddd',
        'St. Vincent',
        'Art rock artist and guitarist with bold visual stage production.',
        'https://images.example.com/performers/st-vincent.jpg'
    ),
    (
        'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee',
        'LCD Soundsystem',
        'Dance-punk collective with extended live sets and analog synth textures.',
        'https://images.example.com/performers/lcd-soundsystem.jpg'
    ),
    (
        'ffffffff-ffff-ffff-ffff-ffffffffffff',
        'Yo-Yo Ma',
        'Cellist performing classical repertoire and cross-cultural collaborations.',
        'https://images.example.com/performers/yo-yo-ma.jpg'
    ),
    (
        '99999999-9999-9999-9999-999999999999',
        'Ali Wong',
        'Stand-up comedian and actor known for sharp observational comedy.',
        'https://images.example.com/performers/ali-wong.jpg'
    ),
    (
        '88888888-8888-8888-8888-888888888888',
        'Blue Note Jazz Collective',
        'Rotating jazz ensemble featuring modern arrangements and guest soloists.',
        'https://images.example.com/performers/blue-note-jazz-collective.jpg'
    )
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name,
    description = EXCLUDED.description,
    image_url = EXCLUDED.image_url;

INSERT INTO events (
    id,
    event_name,
    event_description,
    start_date,
    end_date,
    venue_id,
    performer_id
)
VALUES
    (
        '10000000-0000-0000-0000-000000000001',
        'The Midnight: Neon Skyline Tour',
        'A full-band synthwave performance with immersive lighting and late-night city visuals.',
        '2026-07-18 20:00:00',
        '2026-07-18 22:30:00',
        '11111111-1111-1111-1111-111111111111',
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'
    ),
    (
        '10000000-0000-0000-0000-000000000002',
        'Mitski Live',
        'An intimate evening of indie rock, art pop, and carefully staged storytelling.',
        '2026-08-02 19:30:00',
        '2026-08-02 21:45:00',
        '33333333-3333-3333-3333-333333333333',
        'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'
    ),
    (
        '10000000-0000-0000-0000-000000000003',
        'Khruangbin Summer Session',
        'Psychedelic funk and soul grooves built for a warm outdoor night.',
        '2026-08-15 19:00:00',
        '2026-08-15 21:30:00',
        '33333333-3333-3333-3333-333333333333',
        'cccccccc-cccc-cccc-cccc-cccccccccccc'
    ),
    (
        '10000000-0000-0000-0000-000000000004',
        'St. Vincent: All Born Screaming',
        'A high-contrast art rock show built around guitar-forward arrangements.',
        '2026-09-05 20:00:00',
        '2026-09-05 22:15:00',
        '44444444-4444-4444-4444-444444444444',
        'dddddddd-dddd-dddd-dddd-dddddddddddd'
    ),
    (
        '10000000-0000-0000-0000-000000000005',
        'LCD Soundsystem Dance Yrself Clean',
        'An extended dance-punk set with deep cuts, percussion, and analog synths.',
        '2026-09-19 21:00:00',
        '2026-09-20 00:00:00',
        '22222222-2222-2222-2222-222222222222',
        'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee'
    ),
    (
        '10000000-0000-0000-0000-000000000006',
        'Yo-Yo Ma: Bach and Beyond',
        'A classical program centered on Bach cello suites and contemporary selections.',
        '2026-10-04 19:30:00',
        '2026-10-04 21:10:00',
        '11111111-1111-1111-1111-111111111111',
        'ffffffff-ffff-ffff-ffff-ffffffffffff'
    ),
    (
        '10000000-0000-0000-0000-000000000007',
        'Ali Wong: Live Comedy Night',
        'A sharp stand-up set for one night only.',
        '2026-10-11 20:00:00',
        '2026-10-11 21:45:00',
        '44444444-4444-4444-4444-444444444444',
        '99999999-9999-9999-9999-999999999999'
    ),
    (
        '10000000-0000-0000-0000-000000000008',
        'Blue Note Late Set',
        'A compact jazz club-style performance with guest soloists and modern standards.',
        '2026-11-06 22:00:00',
        '2026-11-06 23:45:00',
        '55555555-5555-5555-5555-555555555555',
        '88888888-8888-8888-8888-888888888888'
    ),
    (
        '10000000-0000-0000-0000-000000000009',
        'The Midnight: West Coast Encore',
        'A second synthwave date featuring an encore-focused setlist.',
        '2026-11-14 20:00:00',
        '2026-11-14 22:30:00',
        '55555555-5555-5555-5555-555555555555',
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'
    ),
    (
        '10000000-0000-0000-0000-000000000010',
        'Khruangbin at United Center',
        'A larger arena date with spacious grooves and a full touring light rig.',
        '2026-12-03 20:00:00',
        '2026-12-03 22:20:00',
        '22222222-2222-2222-2222-222222222222',
        'cccccccc-cccc-cccc-cccc-cccccccccccc'
    )
ON CONFLICT (id) DO UPDATE SET
    event_name = EXCLUDED.event_name,
    event_description = EXCLUDED.event_description,
    start_date = EXCLUDED.start_date,
    end_date = EXCLUDED.end_date,
    venue_id = EXCLUDED.venue_id,
    performer_id = EXCLUDED.performer_id;

COMMIT;
