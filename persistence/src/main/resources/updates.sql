-- Sprint 2
ALTER TABLE sport_session ADD COLUMN IF NOT EXISTS group_name VARCHAR(50);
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

ALTER TABLE event_futbol_stats DROP CONSTRAINT IF EXISTS event_futbol_stats_u_id_fkey;
ALTER TABLE event_futbol_stats DROP CONSTRAINT IF EXISTS event_futbol_stats_ev_id_fkey;

ALTER TABLE event_tennis_stats DROP CONSTRAINT IF EXISTS event_tennis_stats_ev_id_fkey;
ALTER TABLE event_tennis_stats DROP CONSTRAINT IF EXISTS event_tennis_stats_u_id_fkey;

ALTER TABLE event_futbol_stats
    ADD CONSTRAINT event_futbol_stats_ev_id_fkey FOREIGN KEY (ev_id) REFERENCES event_sport(ev_id) ON DELETE CASCADE;

ALTER TABLE event_futbol_stats
    ADD CONSTRAINT event_futbol_stats_u_id_fkey FOREIGN KEY (u_id) REFERENCES user_accounts(u_id) ON DELETE CASCADE;

ALTER TABLE event_tennis_stats
    ADD CONSTRAINT event_tennis_stats_ev_id_fkey FOREIGN KEY (ev_id) REFERENCES event_sport(ev_id) ON DELETE CASCADE;

ALTER TABLE event_tennis_stats
    ADD CONSTRAINT event_tennis_stats_u_id_fkey FOREIGN KEY (u_id) REFERENCES user_accounts(u_id) ON DELETE CASCADE;



ALTER TABLE event_sport
    ADD COLUMN already_uploaded BOOLEAN DEFAULT FALSE;

UPDATE event_sport es
    SET already_uploaded = TRUE where (es.finished = true AND win_team != 0) or EXISTS(
        SELECT 1 from event_futbol_stats eft
        WHERE eft.ev_id = es.ev_id AND eft.already_uploaded = TRUE
        UNION SELECT 1 from event_tennis_stats ets
        WHERE ets.ev_id = es.ev_id AND ets.already_uploaded = TRUE
);

ALTER TABLE event_futbol_stats
    DROP COLUMN IF EXISTS already_uploaded;

ALTER TABLE event_tennis_stats
    DROP COLUMN IF EXISTS already_uploaded;


--          Quiero que las personas que ya hicieron login antes y no estaba el tomar un idioma pasen a tomar ingles
BEGIN;
UPDATE user_accounts
SET u_language = 'en'
WHERE u_language IS NULL
   OR TRIM(u_language) = '';
COMMIT;


ALTER TABLE user_accounts
    ADD COLUMN is_guest BOOLEAN DEFAULT FALSE;
