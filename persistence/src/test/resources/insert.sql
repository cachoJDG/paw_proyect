-- Clear all tables to ensure a clean state
DELETE FROM session_requests;
DELETE FROM users_per_session;
DELETE FROM event_futbol_stats;
DELETE FROM event_tennis_stats;
DELETE FROM event_sport;
DELETE FROM sport_session;
DELETE FROM mail_verification_requests;
DELETE FROM images;
DELETE FROM user_accounts;

-- User accounts
INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id)
VALUES ('98510031-237a-4b31-9e4a-ee5a7766b237', 'test@example.com', 'password', 'John', 'Doe', 'en', FALSE, TRUE, NULL);

INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id)
VALUES ('00000000-0000-0000-0000-000000000001', 'jgago@gmail.com', 'old_pass', 'Juan', 'Gago', 'en', FALSE, FALSE, 0);

INSERT INTO user_accounts (u_id, mail, is_guest, is_verified)
VALUES ('00000000-0000-0000-0000-000000000002', 'guest@example.com', TRUE, TRUE);

INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id)
VALUES ('00000000-0000-0000-0000-000000000003', 'testrequest@example.com', '', '', '', 'en', FALSE, TRUE, NULL);

INSERT INTO user_accounts (u_id, mail, password, firstname, lastname, u_language, is_guest, is_verified, image_id)
VALUES ('98510031-237a-4b31-9e4a-ee5a7766b238', 'participant@example.com', NULL, NULL, NULL, 'en', FALSE, TRUE, NULL);


-- Mail verification request
INSERT INTO mail_verification_requests (verification_code, u_id, expires_at)
VALUES ('11111111-1111-1111-1111-111111111111', '00000000-0000-0000-0000-000000000001', CURRENT_TIMESTAMP + INTERVAL '10 minutes');

-- Sport sessions
INSERT INTO sport_session (s_id, sport, creator_id, description, max_participants, date_created, group_name, is_private, location)
VALUES (1, 'FOOTBALL', '00000000-0000-0000-0000-000000000003', 'Seeded session', 20, CURRENT_DATE, 'SeedGroup', FALSE, 'SeedLocation');

-- Users per session
INSERT INTO users_per_session (u_id, s_id)
VALUES ('98510031-237a-4b31-9e4a-ee5a7766b238', 1);