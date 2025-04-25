-- Sprint 2
ALTER TABLE sport_session ADD COLUMN IF NOT EXISTS group_name VARCHAR(50);
ALTER TABLE user_accounts ADD COLUMN IF NOT EXISTS is_anonymous VARCHAR(10);
ALTER TABLE sport_session ADD COLUMN IF NOT EXISTS image_id INT;
ALTER TABLE user_accounts ALTER COLUMN gender TYPE VARCHAR(100);
ALTER TABLE event_sport ADD COLUMN IF NOT EXISTS finished BOOLEAN DEFAULT FALSE;
ALTER TABLE event_futbol_stats ADD COLUMN IF NOT EXISTS already_uploaded BOOLEAN DEFAULT FALSE;

ALTER TABLE event_tennis_stats ADD COLUMN IF NOT EXISTS already_uploaded BOOLEAN DEFAULT FALSE; // Primero crear la de tennis

ALTER TABLE event_sport ADD COLUMN IF NOT EXISTS participants INT DEFAULT 0;
ALTER TABLE session_user_stats RENAME TO sessionFootball_user_stats;
BEGIN;
UPDATE event_sport es
SET participants = (
    SELECT COUNT(DISTINCT u_id)
    FROM (
             SELECT u_id FROM event_futbol_stats WHERE ev_id = es.ev_id
             UNION
             SELECT u_id FROM event_tennis_stats WHERE ev_id = es.ev_id
         ) AS combined_participants
) where participants = 0;
COMMIT;



----- Sprint 3 -----
