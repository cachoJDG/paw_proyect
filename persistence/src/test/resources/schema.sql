-- ----------------------------------------
-- Limpiar vistas y tablas (en orden inverso de dependencia)
-- ----------------------------------------
DROP VIEW IF EXISTS sessionTennis_user_stats CASCADE;
DROP VIEW IF EXISTS sessionFootball_user_stats CASCADE;
DROP VIEW IF EXISTS user_tennis_stats CASCADE;
DROP VIEW IF EXISTS user_futbol_stats CASCADE;

DROP TABLE IF EXISTS session_invitations CASCADE;
DROP TABLE IF EXISTS session_requests CASCADE;
DROP TABLE IF EXISTS mail_verification_requests CASCADE;
DROP TABLE IF EXISTS event_tennis_stats CASCADE;
DROP TABLE IF EXISTS event_futbol_stats CASCADE;
DROP TABLE IF EXISTS event_sport CASCADE;
DROP TABLE IF EXISTS users_per_session CASCADE;
DROP TABLE IF EXISTS sport_session CASCADE;
DROP TABLE IF EXISTS images CASCADE;
DROP TABLE IF EXISTS user_accounts CASCADE;

-- ----------------------------------------
-- Tabla principal de usuarios
-- ----------------------------------------
CREATE TABLE IF NOT EXISTS user_accounts (
                               u_id             UUID PRIMARY KEY,
                               firstname        VARCHAR(50),
                               lastname         VARCHAR(50),
                               mail             VARCHAR(100) NOT NULL UNIQUE,
                               password         VARCHAR(100),
                               u_language       VARCHAR(10),
                               is_guest         BOOLEAN DEFAULT FALSE,
                               is_verified      BOOLEAN DEFAULT FALSE,
                               image_id         INTEGER
);

-- ----------------------------------------
-- Tabla de imágenes
-- ----------------------------------------
CREATE TABLE IF NOT EXISTS images (
                        image_id   INTEGER IDENTITY PRIMARY KEY,
                        content    BLOB NOT NULL,
                        mime_type VARCHAR(255),
                        uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------
-- Tabla de sesiones
-- ----------------------------------------
CREATE TABLE sport_session (
                               s_id             INTEGER IDENTITY PRIMARY KEY,
                               sport            VARCHAR(50),
                               creator_id       UUID,
                               description      CLOB,
                               max_participants INTEGER DEFAULT 20,
                               date_created     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               location         VARCHAR(100),
                               image_id         INTEGER,
                               group_name       VARCHAR(50),
                               is_private       BOOLEAN DEFAULT FALSE,
                               FOREIGN KEY (creator_id) REFERENCES user_accounts(u_id),
                               FOREIGN KEY (image_id)   REFERENCES images(image_id)
);

-- ----------------------------------------
-- Tabla many-to-many usuarios ↔ sesiones
-- ----------------------------------------
CREATE TABLE users_per_session (
                                   s_id INTEGER,
                                   u_id UUID,
                                   PRIMARY KEY (s_id, u_id),
                                   FOREIGN KEY (s_id) REFERENCES sport_session(s_id),
                                   FOREIGN KEY (u_id) REFERENCES user_accounts(u_id)
);

-- ----------------------------------------
-- Eventos
-- ----------------------------------------
CREATE TABLE event_sport (
                             ev_id           INTEGER IDENTITY PRIMARY KEY,
                             s_id            INTEGER,
                             scheduled_at    TIMESTAMP NOT NULL,
                             location        VARCHAR(100),
                             max_participants INTEGER DEFAULT 10,
                             win_team        INTEGER,
                             finished        BOOLEAN DEFAULT FALSE,
                             already_uploaded BOOLEAN DEFAULT FALSE,
                             invalid_event   BOOLEAN DEFAULT FALSE,
                             FOREIGN KEY (s_id) REFERENCES sport_session(s_id)
);

-- ----------------------------------------
-- Estadísticas de tenis por evento
-- ----------------------------------------
CREATE TABLE event_tennis_stats (
                                    ev_id            INTEGER,
                                    u_id             UUID,
                                    set_1_games_won  INTEGER DEFAULT 0,
                                    set_2_games_won  INTEGER DEFAULT 0,
                                    set_3_games_won  INTEGER DEFAULT 0,
                                    set_4_games_won  INTEGER DEFAULT 0,
                                    set_5_games_won  INTEGER DEFAULT 0,
                                    aces             INTEGER DEFAULT 0,
                                    double_faults    INTEGER DEFAULT 0,
                                    team             INTEGER DEFAULT 0,
                                    PRIMARY KEY (ev_id, u_id),
                                    FOREIGN KEY (ev_id) REFERENCES event_sport(ev_id) ON DELETE CASCADE,
                                    FOREIGN KEY (u_id)  REFERENCES user_accounts(u_id) ON DELETE CASCADE
);

-- ----------------------------------------
-- Estadísticas de fútbol por evento
-- ----------------------------------------
CREATE TABLE event_futbol_stats (
                                    ev_id         INTEGER,
                                    u_id          UUID,
                                    goals         INTEGER DEFAULT 0,
                                    assists       INTEGER DEFAULT 0,
                                    team          INTEGER DEFAULT 0,
                                    card_status   VARCHAR(10),
                                    minutes_played INTEGER DEFAULT 0,
                                    PRIMARY KEY (ev_id, u_id),
                                    FOREIGN KEY (ev_id) REFERENCES event_sport(ev_id) ON DELETE CASCADE,
                                    FOREIGN KEY (u_id)  REFERENCES user_accounts(u_id) ON DELETE CASCADE
);

-- ----------------------------------------
-- Peticiones de verificación de mail
-- ----------------------------------------
CREATE TABLE mail_verification_requests (
                                            u_id             UUID,
                                            verification_code UUID PRIMARY KEY,
                                            expires_at       TIMESTAMP NOT NULL,
                                            FOREIGN KEY (u_id) REFERENCES user_accounts(u_id)
                                                ON DELETE CASCADE ON UPDATE RESTRICT
);

-- ----------------------------------------
-- Peticiones de unirse a sesión
-- ----------------------------------------
CREATE TABLE session_requests (
                                  s_id INTEGER,
                                  u_id UUID,
                                  PRIMARY KEY (s_id, u_id),
                                  FOREIGN KEY (s_id) REFERENCES sport_session(s_id) ON DELETE CASCADE,
                                  FOREIGN KEY (u_id) REFERENCES user_accounts(u_id) ON DELETE CASCADE
);

-- ----------------------------------------
-- Invitaciones a sesión privada
-- ----------------------------------------
CREATE TABLE session_invitations (
                                     s_id INTEGER,
                                     u_id UUID,
                                     PRIMARY KEY (s_id, u_id),
                                     FOREIGN KEY (s_id) REFERENCES sport_session(s_id) ON DELETE CASCADE,
                                     FOREIGN KEY (u_id) REFERENCES user_accounts(u_id) ON DELETE CASCADE
);

-- ----------------------------------------
-- Vistas de estadísticas agregadas
-- ----------------------------------------
CREATE VIEW user_futbol_stats AS
SELECT
    eft.u_id,
    SUM(eft.goals) AS goals,
    SUM(eft.assists) AS assists,
    SUM(CASE WHEN es.win_team = eft.team AND es.win_team <> 0 THEN 1 ELSE 0 END) AS wins,
    SUM(CASE WHEN es.win_team <> eft.team AND es.win_team <> 0 THEN 1 ELSE 0 END) AS defeats,
    SUM(CASE WHEN eft.card_status = 'yellow' THEN 1 ELSE 0 END) AS yellow_cards,
    SUM(CASE WHEN eft.card_status = 'red' THEN 1 ELSE 0 END) AS red_cards,
    ROUND(
            CASE WHEN COUNT(*)=0 THEN 0
                 ELSE 100.0*SUM(CASE WHEN eft.team=es.win_team AND es.win_team<>0 THEN 1 ELSE 0 END)/COUNT(*)
                END
        ,2) AS win_rate,
    SUM(eft.minutes_played) AS minutes_played,
    COUNT(CASE WHEN eft.team<>0 THEN 1 END) AS total_matches
FROM event_futbol_stats eft
         JOIN event_sport es ON eft.ev_id=es.ev_id
GROUP BY eft.u_id;

CREATE VIEW user_tennis_stats AS
SELECT
    ets.u_id,
    SUM(
            COALESCE(ets.set_1_games_won,0) +
            COALESCE(ets.set_2_games_won,0) +
            COALESCE(ets.set_3_games_won,0) +
            COALESCE(ets.set_4_games_won,0) +
            COALESCE(ets.set_5_games_won,0)
    ) AS total_games_won,
    SUM(
            COALESCE(opp_stats.set_1_games_won,0) +
            COALESCE(opp_stats.set_2_games_won,0) +
            COALESCE(opp_stats.set_3_games_won,0) +
            COALESCE(opp_stats.set_4_games_won,0) +
            COALESCE(opp_stats.set_5_games_won,0)
    ) AS total_games_lost,
    SUM(ets.aces) AS aces,
    SUM(ets.double_faults) AS double_faults,
    COUNT(*) AS total_matches,
    SUM(
            (CASE WHEN (COALESCE(ets.set_1_games_won,-1) > COALESCE(opp_stats.set_1_games_won,-1)) THEN 1 ELSE 0 END) +
                                                                                       (CASE WHEN (COALESCE(ets.set_2_games_won,-1) > COALESCE(opp_stats.set_2_games_won,-1)) THEN 1 ELSE 0 END) +
                                                                                                                                                                  (CASE WHEN(COALESCE(ets.set_3_games_won,-1) > COALESCE(opp_stats.set_3_games_won,-1)) THEN 1 ELSE 0 END) +
                                                                                                                                                                                                                                             (CASE WHEN (COALESCE(ets.set_4_games_won,-1) > COALESCE(opp_stats.set_4_games_won,-1)) THEN 1 ELSE 0 END) +
                                                                                                                                                                                                                                                                                                                        (CASE WHEN (COALESCE(ets.set_5_games_won,-1) > COALESCE(opp_stats.set_5_games_won,-1)) THEN 1 ELSE 0 END)
    ) AS total_sets_won,
    SUM(
            (CASE WHEN (COALESCE(opp_stats.set_1_games_won,-1) > COALESCE(ets.set_1_games_won,-1)) THEN 1 ELSE 0 END) +
                                                                                       (CASE WHEN (COALESCE(opp_stats.set_2_games_won,-1) > COALESCE(ets.set_2_games_won,-1)) THEN 1 ELSE 0 END) +
                                                                                                                                                                  (CASE WHEN (COALESCE(opp_stats.set_3_games_won,-1) > COALESCE(ets.set_3_games_won,-1)) THEN 1 ELSE 0 END) +
                                                                                                                                                                                                                                             (CASE WHEN (COALESCE(opp_stats.set_4_games_won,-1) > COALESCE(ets.set_4_games_won,-1)) THEN 1 ELSE 0 END) +
                                                                                                                                                                                                                                                                                                                        (CASE WHEN (COALESCE(opp_stats.set_5_games_won,-1) > COALESCE(ets.set_5_games_won,-1)) THEN 1 ELSE 0 END)
    ) AS total_sets_lost,
    SUM(CASE WHEN ets.team = es.win_team AND es.win_team <> 0 THEN 1 ELSE 0 END) AS wins,
    SUM(CASE WHEN ets.team <> es.win_team AND es.win_team <> 0 THEN 1 ELSE 0 END) AS defeats,
    ROUND(
            CASE WHEN COUNT(*) = 0 THEN 0
                 ELSE 100.0 * SUM(CASE WHEN ets.team = es.win_team AND es.win_team <> 0 THEN 1 ELSE 0 END) / COUNT(*)
                END
        , 2) AS win_rate
FROM event_tennis_stats ets
         JOIN event_sport es ON ets.ev_id = es.ev_id
         LEFT JOIN (
    SELECT ev_id, team,
           AVG(set_1_games_won) AS set_1_games_won,
           AVG(set_2_games_won) AS set_2_games_won,
           AVG(set_3_games_won) AS set_3_games_won,
           AVG(set_4_games_won) AS set_4_games_won,
           AVG(set_5_games_won) AS set_5_games_won
    FROM event_tennis_stats
    WHERE team <> 0
    GROUP BY ev_id, team
) AS opp_stats
                   ON ets.ev_id = opp_stats.ev_id AND ets.team <> opp_stats.team
WHERE es.finished = TRUE AND ets.team <> 0
GROUP BY ets.u_id;


CREATE VIEW sessionFootball_user_stats AS
SELECT
    es.s_id,
    eft.u_id,
    SUM(eft.goals) AS goals,
    SUM(eft.assists) AS assists,
    SUM(eft.minutes_played) AS minutes_played,
    SUM(CASE WHEN eft.card_status='yellow' THEN 1 ELSE 0 END) AS yellow_cards,
    SUM(CASE WHEN eft.card_status='red' THEN 1 ELSE 0 END) AS red_cards,
    COUNT(*) AS participations,
    SUM(CASE WHEN eft.team=es.win_team AND es.win_team<>0 THEN 1 ELSE 0 END) AS wins,
    SUM(CASE WHEN eft.team<>es.win_team AND es.win_team<>0 THEN 1 ELSE 0 END) AS defeats,
    ROUND(
            CASE WHEN COUNT(*)=0 THEN 0
                 ELSE 100.0*SUM(CASE WHEN eft.team=es.win_team AND es.win_team<>0 THEN 1 ELSE 0 END)/COUNT(*)
                END
        ,2) AS win_rate
FROM event_futbol_stats eft
         JOIN event_sport es ON eft.ev_id=es.ev_id
WHERE es.finished=TRUE AND eft.team<>0
GROUP BY es.s_id, eft.u_id;

CREATE VIEW sessionTennis_user_stats AS
SELECT
    es.s_id,
    ets.u_id,
    SUM(
            COALESCE(ets.set_1_games_won,0)
                +COALESCE(ets.set_2_games_won,0)
                +COALESCE(ets.set_3_games_won,0)
                +COALESCE(ets.set_4_games_won,0)
                +COALESCE(ets.set_5_games_won,0)
    ) AS games_won,
    SUM(ets.aces) AS aces,
    SUM(ets.double_faults) AS double_faults,
    COUNT(*) AS participations,
    SUM(CASE WHEN ets.team=es.win_team AND es.win_team<>0 THEN 1 ELSE 0 END) AS wins,
    SUM(CASE WHEN ets.team<>es.win_team AND es.win_team<>0 THEN 1 ELSE 0 END) AS defeats,
    ROUND(
            CASE WHEN COUNT(*)=0 THEN 0
                 ELSE 100.0*SUM(CASE WHEN ets.team=es.win_team AND es.win_team<>0 THEN 1 ELSE 0 END)/COUNT(*)
                END
        ,2) AS win_rate
FROM event_tennis_stats ets
         JOIN event_sport es ON ets.ev_id=es.ev_id
WHERE es.finished=TRUE AND ets.team<>0
GROUP BY es.s_id, ets.u_id;
