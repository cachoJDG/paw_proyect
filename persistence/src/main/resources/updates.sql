-- Sprint 2
ALTER TABLE sport_session ADD COLUMN IF NOT EXISTS group_name VARCHAR(50);
ALTER TABLE sport_session ADD COLUMN IF NOT EXISTS image_id INT;
ALTER TABLE event_sport ADD COLUMN IF NOT EXISTS finished BOOLEAN DEFAULT FALSE;
ALTER TABLE event_futbol_stats ADD COLUMN IF NOT EXISTS already_uploaded BOOLEAN DEFAULT FALSE;

ALTER TABLE event_tennis_stats ADD COLUMN IF NOT EXISTS already_uploaded BOOLEAN DEFAULT FALSE;

ALTER TABLE event_sport ADD COLUMN IF NOT EXISTS participants INT DEFAULT 0;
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

-- Mimso dia desde aca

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

-- Hasta aca

UPDATE sport_session
SET location = '-'
WHERE location NOT IN (
                       'Almagro', 'Balvanera', 'Barracas', 'Belgrano', 'Boedo', 'Caballito',
                       'Chacarita', 'Coghlan', 'Colegiales', 'Constitución', 'Flores', 'Floresta',
                       'La Boca', 'La Paternal', 'Liniers', 'Mataderos', 'Monte Castro', 'Montserrat',
                       'Nueva Pompeya', 'Núñez', 'Palermo', 'Parque Avellaneda', 'Parque Chacabuco',
                       'Parque Chas', 'Parque Patricios', 'Puerto Madero', 'Recoleta', 'Retiro',
                       'Saavedra', 'San Cristóbal', 'San Nicolás', 'San Telmo', 'Vélez Sarsfield',
                       'Versalles', 'Villa Crespo', 'Villa del Parque', 'Villa Devoto',
                       'Villa General Mitre', 'Villa Lugano', 'Villa Luro', 'Villa Ortúzar',
                       'Villa Pueyrredón', 'Villa Real', 'Villa Riachuelo', 'Villa Santa Rita',
                       'Villa Soldati', 'Villa Urquiza'
    );

ALTER TABLE sport_session DROP COLUMN IF EXISTS current_participants;
ALTER TABLE user_accounts DROP COLUMN IF EXISTS gender;
ALTER TABLE user_accounts DROP COLUMN IF EXISTS birthdate;


--          Quiero que las personas que ya hicieron login antes y no estaba el tomar un idioma pasen a tomar ingles
BEGIN;
UPDATE user_accounts
SET u_language = 'en'
WHERE u_language IS NULL
   OR TRIM(u_language) = '';
COMMIT;


ALTER TABLE user_accounts
    ADD COLUMN is_guest BOOLEAN DEFAULT FALSE;

ALTER TABLE sport_session
    ADD COLUMN IF NOT EXISTS is_private BOOLEAN DEFAULT FALSE;

-- Tabla para requests de unirse a un grupo
CREATE TABLE IF NOT EXISTS session_requests (
                                              s_id INT REFERENCES sport_session(s_id) on delete cascade ,
                                              u_id UUID REFERENCES user_accounts(u_id) on delete cascade ,
                                              primary key (s_id, u_id)
);

ALTER TABLE user_accounts
    ADD COLUMN IF NOT EXISTS is_verified BOOLEAN DEFAULT FALSE;
-- los defaults no me estan andando por alguna razon asi que le digo a mano que lo setee como false por las dudas
UPDATE user_accounts set is_verified = false where is_verified IS NULL;

CREATE TABLE IF NOT EXISTS mail_verification_requests (
                                                          u_id UUID REFERENCES user_accounts(u_id) UNIQUE,
                                                          verification_code UUID NOT NULL default gen_random_uuid(),
                                                          expires_at TIMESTAMP NOT NULL,
                                                          PRIMARY KEY (verification_code)
);

ALTER TABLE mail_verification_requests
    drop constraint if exists mail_verification_requests_u_id_fkey;

ALTER TABLE mail_verification_requests
    add constraint mail_verification_requests_u_id_fkey foreign key (u_id) references user_accounts(u_id) on delete cascade;

ALTER TABLE user_accounts ALTER COLUMN u_id DROP DEFAULT;
ALTER TABLE mail_verification_requests ALTER COLUMN verification_code DROP DEFAULT;


-- Aca estoy chequeando si hay un evento que este marcado como terminado, pero es invalido.
-- en ese caso, pongo que NO esta terminado, pongo que es invalido y por las dudas que no le cargaron estadisticas

UPDATE event_sport SET invalid_event = true, finished = false, already_uploaded = false WHERE finished = true and invalid_event = false
                                              AND (NOT EXISTS(select 1
                                                              from event_futbol_stats eft
                                                              where eft.ev_id = event_sport.ev_id
                                                                and eft.team = 1
                                                              UNION
                                                              select 1
                                                              from event_tennis_stats ets
                                                              where ets.ev_id = event_sport.ev_id
                                                                and ets.team = 1)
        OR NOT EXISTS(select 1
                      from event_futbol_stats eft
                      where eft.ev_id = event_sport.ev_id
                        and eft.team = 2
                      UNION
                      select 1
                      from event_tennis_stats ets
                      where ets.ev_id = event_sport.ev_id
                        and ets.team = 2)
        );

-- 9 de mayo
ALTER TABLE event_sport drop column if exists participants;

ALTER TABLE event_sport
    ADD COLUMN IF NOT EXISTS invalid_event BOOLEAN DEFAULT FALSE;
UPDATE event_sport set invalid_event = false where event_sport.invalid_event IS NULL;


------ Ya ejecute todo lo q esta arriba de aca


-- 11 de mayo, fijate si es necesario, me estaba tirando que no le gustaba que le cambie el nombre
-- a la vista y que lo haga asi
ALTER VIEW sessiontennis_user_stats RENAME COLUMN winrate to  win_rate;
ALTER VIEW sessionfootball_user_stats RENAME COLUMN winrate to  win_rate;
ALTER VIEW user_futbol_stats RENAME COLUMN winrate to  win_rate;
ALTER VIEW user_tennis_stats RENAME COLUMN winrate to win_rate;


-- 12 de mayo
CREATE TABLE IF NOT EXISTS session_invitations (
                                                   s_id INT REFERENCES sport_session(s_id) on delete cascade ,
                                                   u_id UUID REFERENCES user_accounts(u_id) on delete cascade ,
                                                   primary key (s_id, u_id)
);

-- 20 de mayo

ALTER TABLE event_sport ALTER COLUMN s_id SET NOT NULL;


-- 27 de mayo

UPDATE event_sport set finished = true where finished IS NULL and scheduled_at < now();

UPDATE event_sport set finished = false where finished IS NULL and scheduled_at > now();

DELETE FROM event_sport ev where (finished = true or scheduled_at < now()) and
    (SELECT COUNT(*)
     FROM (
              SELECT u_id
              FROM event_futbol_stats es
              WHERE ev.ev_id = es.ev_id
              UNION
              SELECT u_id
              FROM event_tennis_stats et
              WHERE ev.ev_id = et.ev_id
          ) as participants_subquery) < 2;


INSERT INTO event_futbol_stats (ev_id, u_id, goals, assists, team, card_status, minutes_played)
SELECT ev.ev_id, s.creator_id, 0, 0, 0, 'none', 0
FROM event_sport ev
         JOIN sport_session s ON ev.s_id = s.s_id
WHERE NOT EXISTS (
    SELECT 1 FROM event_futbol_stats eft WHERE eft.ev_id = ev.ev_id AND eft.u_id = s.creator_id
    UNION
    SELECT 1 FROM event_tennis_stats ets WHERE ets.ev_id = ev.ev_id AND ets.u_id = s.creator_id
) and s.sport = 'FOOTBALL';

INSERT INTO event_tennis_stats (ev_id, u_id, set_1_games_won, set_2_games_won, set_3_games_won, set_4_games_won, set_5_games_won, aces, double_faults, team)
SELECT ev.ev_id, s.creator_id, 0, 0, 0, 0, 0, 0, 0, 0
FROM event_sport ev
         JOIN sport_session s ON ev.s_id = s.s_id
WHERE NOT EXISTS (
    SELECT 1 FROM event_futbol_stats eft WHERE eft.ev_id = ev.ev_id AND eft.u_id = s.creator_id
    UNION
    SELECT 1 FROM event_tennis_stats ets WHERE ets.ev_id = ev.ev_id AND ets.u_id = s.creator_id
) AND s.sport = 'TENNIS';