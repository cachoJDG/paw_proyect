-- Tabla principal de usuarios
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS user_accounts (
    u_id UUID PRIMARY KEY,
    firstname VARCHAR(50),
    lastname VARCHAR(50),
    mail VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100),
    u_language VARCHAR(10),
    is_guest BOOLEAN DEFAULT FALSE,
    is_verified BOOLEAN DEFAULT FALSE,
    image_id INT -- Referencia a la tabla de imágenes (sin FOREIGN KEY por pauta)
    );

CREATE TABLE IF NOT EXISTS mail_verification_requests (
    u_id UUID REFERENCES user_accounts(u_id)  on delete cascade on update RESTRICT UNIQUE,
    verification_code UUID NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    PRIMARY KEY (verification_code)
);


-- Tabla para guardar imágenes
CREATE TABLE IF NOT EXISTS images (
    image_id SERIAL PRIMARY KEY,
    content BYTEA NOT NULL, -- Acá va el array de bytes de la imagen
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- Tabla principal de sesiones
CREATE TABLE IF NOT EXISTS sport_session (
    s_id SERIAL PRIMARY KEY,
    sport VARCHAR(50),
    creator_id UUID REFERENCES user_accounts(u_id),
    description TEXT,
    max_participants INT DEFAULT 20,
    date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    location VARCHAR(100),
    image_id INT, -- Referencia a la tabla de imágenes (sin FOREIGN KEY por pauta)
    group_name VARCHAR(50),
    is_private BOOLEAN DEFAULT FALSE
    );

-- Usuarios por sesión (relación muchos a muchos)
CREATE TABLE IF NOT EXISTS users_per_session (
    s_id INT REFERENCES sport_session(s_id),
    u_id UUID REFERENCES user_accounts(u_id),
    PRIMARY KEY (s_id, u_id)
    );

CREATE TABLE IF NOT EXISTS event_sport(
    ev_id SERIAL PRIMARY KEY,
    s_id INT REFERENCES sport_session(s_id),
    scheduled_at TIMESTAMP NOT NULL,
    location VARCHAR(100),
    max_participants INT DEFAULT 10,
    win_team INT, -- 1 = Win team 1, 2 = Win team 2
    finished BOOLEAN DEFAULT FALSE,
    already_uploaded BOOLEAN DEFAULT FALSE,
    invalid_event BOOLEAN DEFAULT FALSE
    );
-- Estadisticas por evento en una sesion de tenis
CREATE TABLE IF NOT EXISTS event_tennis_stats (
    ev_id INT REFERENCES event_sport(ev_id) on delete cascade ,
    u_id UUID REFERENCES user_accounts(u_id) on delete cascade ,
    set_1_games_won INT DEFAULT 0,
    set_2_games_won INT DEFAULT 0,
    set_3_games_won INT DEFAULT 0,
    set_4_games_won INT DEFAULT 0,
    set_5_games_won INT DEFAULT 0,
    aces INT DEFAULT 0,
    double_faults INT DEFAULT 0,
    team INT DEFAULT 0,
    PRIMARY KEY (ev_id, u_id)
    );


-- Estadísticas por evento en una sesión
CREATE TABLE IF NOT EXISTS event_futbol_stats (
    ev_id INT REFERENCES event_sport(ev_id) on delete cascade,
    u_id UUID REFERENCES user_accounts(u_id) on delete cascade,
    goals INT DEFAULT 0,
    assists INT DEFAULT 0,
    team  INT DEFAULT 0,
    card_status VARCHAR(10), -- 'none', 'yellow', 'red'
    minutes_played INT DEFAULT 0, -- minutos en cancha
    PRIMARY KEY (ev_id, u_id)
);

-- Tabla para requests de unirse a un grupo
CREATE TABLE IF NOT EXISTS session_requests (
    s_id INT REFERENCES sport_session(s_id) on delete cascade ,
    u_id UUID REFERENCES user_accounts(u_id) on delete cascade ,
    primary key (s_id, u_id)
);

-- Invitaciones para unirse a una sesion privada
CREATE TABLE IF NOT EXISTS session_invitations (
    s_id INT REFERENCES sport_session(s_id) on delete cascade ,
    u_id UUID REFERENCES user_accounts(u_id) on delete cascade ,
    primary key (s_id, u_id)
);



CREATE OR REPLACE VIEW user_futbol_stats AS
SELECT
    eft.u_id,
    SUM(eft.goals) AS goals,
    SUM(eft.assists) AS assists,
    SUM(CASE WHEN es.win_team = eft.team and es.win_team != 0  THEN 1 ELSE 0 END) AS wins,
    SUM(CASE WHEN es.win_team <> eft.team and es.win_team != 0 THEN 1 ELSE 0 END) AS defeats,
    SUM(CASE WHEN eft.card_status = 'yellow' THEN 1 ELSE 0 END) AS yellow_cards,
    SUM(CASE WHEN eft.card_status = 'red' THEN 1 ELSE 0 END) AS red_cards,
    ROUND(
            CASE
                WHEN COUNT(*) = 0 THEN 0
                ELSE 100.0 * SUM(CASE WHEN eft.team = es.win_team and es.win_team != 0 THEN 1 ELSE 0 END) / COUNT(*)
                END, 2
    )                                                           AS win_rate,
    SUM(eft.minutes_played) AS minutes_played,
    COUNT(CASE WHEN eft.team != 0 THEN 1 ELSE 0 END) AS total_matches
FROM event_futbol_stats eft
         JOIN event_sport es ON eft.ev_id = es.ev_id
GROUP BY eft.u_id;


CREATE OR REPLACE VIEW user_tennis_stats AS
SELECT
    ets.u_id,

    SUM(
            COALESCE(ets.set_1_games_won, 0) +
            COALESCE(ets.set_2_games_won, 0) +
            COALESCE(ets.set_3_games_won, 0) +
            COALESCE(ets.set_4_games_won, 0) +
            COALESCE(ets.set_5_games_won, 0)
    ) AS total_games_won,

    SUM(
            COALESCE(opp_stats.set_1_games_won, 0) +
            COALESCE(opp_stats.set_2_games_won, 0) +
            COALESCE(opp_stats.set_3_games_won, 0) +
            COALESCE(opp_stats.set_4_games_won, 0) +
            COALESCE(opp_stats.set_5_games_won, 0)
    ) AS total_games_lost,

    SUM(ets.aces) AS aces,
    SUM(ets.double_faults) AS double_faults,

    COUNT(*) AS total_matches,

    SUM(
            (COALESCE(ets.set_1_games_won, -1) > COALESCE(opp_stats.set_1_games_won, -1))::int +
            (COALESCE(ets.set_2_games_won, -1) > COALESCE(opp_stats.set_2_games_won, -1))::int +
            (COALESCE(ets.set_3_games_won, -1) > COALESCE(opp_stats.set_3_games_won, -1))::int +
            (COALESCE(ets.set_4_games_won, -1) > COALESCE(opp_stats.set_4_games_won, -1))::int +
            (COALESCE(ets.set_5_games_won, -1) > COALESCE(opp_stats.set_5_games_won, -1))::int
    ) AS total_sets_won,

    SUM(
            (COALESCE(opp_stats.set_1_games_won, -1) > COALESCE(ets.set_1_games_won, -1))::int +
            (COALESCE(opp_stats.set_2_games_won, -1) > COALESCE(ets.set_2_games_won, -1))::int +
            (COALESCE(opp_stats.set_3_games_won, -1) > COALESCE(ets.set_3_games_won, -1))::int +
            (COALESCE(opp_stats.set_4_games_won, -1) > COALESCE(ets.set_4_games_won, -1))::int +
            (COALESCE(opp_stats.set_5_games_won, -1) > COALESCE(ets.set_5_games_won, -1))::int
    ) AS total_sets_lost,

    SUM(CASE WHEN ets.team = es.win_team AND es.win_team != 0 THEN 1 ELSE 0 END) AS wins,
    SUM(CASE WHEN ets.team <> es.win_team AND es.win_team != 0 THEN 1 ELSE 0 END) AS defeats,

    ROUND(
            CASE WHEN COUNT(*) = 0 THEN 0
                 ELSE 100.0 * SUM(CASE WHEN ets.team = es.win_team AND es.win_team != 0 THEN 1 ELSE 0 END) / COUNT(*)
                END, 2
    ) AS win_rate

FROM event_tennis_stats ets
         JOIN event_sport es ON ets.ev_id = es.ev_id

-- Aggregate stats for the opposing team in each event
         LEFT JOIN (
    SELECT
        ev_id,
        team,
        AVG(set_1_games_won) AS set_1_games_won,
        AVG(set_2_games_won) AS set_2_games_won,
        AVG(set_3_games_won) AS set_3_games_won,
        AVG(set_4_games_won) AS set_4_games_won,
        AVG(set_5_games_won) AS set_5_games_won
    FROM event_tennis_stats
    WHERE team != 0
    GROUP BY ev_id, team
) AS opp_stats ON ets.ev_id = opp_stats.ev_id AND ets.team <> opp_stats.team

WHERE es.finished = TRUE AND ets.team != 0
GROUP BY ets.u_id;


CREATE OR REPLACE VIEW sessionFootball_user_stats AS
         -- === FÚTBOL STATS ===
         SELECT
             es.s_id,
             eft.u_id,
             SUM(eft.goals)                                              AS goals,
             SUM(eft.assists)                                            AS assists,
             SUM(eft.minutes_played)                                     AS minutes_played,
             SUM(CASE WHEN eft.card_status = 'yellow' THEN 1 ELSE 0 END) AS yellow_cards,
             SUM(CASE WHEN eft.card_status = 'red' THEN 1 ELSE 0 END)    AS red_cards,

             COUNT(CASE WHEN eft.team != 0 THEN 1  ELSE 0 END)                   AS participations,
             SUM(CASE WHEN eft.team = es.win_team and es.win_team != 0  THEN 1 ELSE 0 END)     AS wins,
             SUM(CASE WHEN eft.team <> es.win_team and es.win_team != 0 THEN 1 ELSE 0 END)    AS defeats,

             ROUND(
                     CASE
                         WHEN COUNT(*) = 0 THEN 0
                         ELSE 100.0 * SUM(CASE WHEN eft.team = es.win_team and es.win_team != 0 THEN 1 ELSE 0 END) / COUNT(*)
                         END, 2
             )                                                           AS win_rate

         FROM event_futbol_stats eft
                  JOIN event_sport es ON eft.ev_id = es.ev_id WHERE es.finished = true and eft.team != 0
    GROUP BY es.s_id, eft.u_id;


DROP VIEW IF EXISTS sessionTennis_user_stats;


CREATE OR REPLACE VIEW sessionTennis_user_stats AS
SELECT
    es.s_id,
    ets.u_id,

    SUM(COALESCE(ets.set_1_games_won, 0) +
        COALESCE(ets.set_2_games_won, 0) +
        COALESCE(ets.set_3_games_won, 0) +
        COALESCE(ets.set_4_games_won, 0) +
        COALESCE(ets.set_5_games_won, 0)) AS games_won,

    SUM(COALESCE(opp_stats.set_1_games_won, 0) +
        COALESCE(opp_stats.set_2_games_won, 0) +
        COALESCE(opp_stats.set_3_games_won, 0) +
        COALESCE(opp_stats.set_4_games_won, 0) +
        COALESCE(opp_stats.set_5_games_won, 0)) AS games_lost,

    SUM((COALESCE(ets.set_1_games_won, -1) > COALESCE(opp_stats.set_1_games_won, -1))::int +
        (COALESCE(ets.set_2_games_won, -1) > COALESCE(opp_stats.set_2_games_won, -1))::int +
        (COALESCE(ets.set_3_games_won, -1) > COALESCE(opp_stats.set_3_games_won, -1))::int +
        (COALESCE(ets.set_4_games_won, -1) > COALESCE(opp_stats.set_4_games_won, -1))::int +
        (COALESCE(ets.set_5_games_won, -1) > COALESCE(opp_stats.set_5_games_won, -1))::int) AS sets_won,

    SUM((COALESCE(opp_stats.set_1_games_won, -1) > COALESCE(ets.set_1_games_won, -1))::int +
        (COALESCE(opp_stats.set_2_games_won, -1) > COALESCE(ets.set_2_games_won, -1))::int +
        (COALESCE(opp_stats.set_3_games_won, -1) > COALESCE(ets.set_3_games_won, -1))::int +
        (COALESCE(opp_stats.set_4_games_won, -1) > COALESCE(ets.set_4_games_won, -1))::int +
        (COALESCE(opp_stats.set_5_games_won, -1) > COALESCE(ets.set_5_games_won, -1))::int) AS sets_lost,

    SUM(ets.aces) AS aces,
    SUM(ets.double_faults) AS double_faults,

    COUNT(*) AS participations,
    SUM(CASE WHEN ets.team = es.win_team AND es.win_team != 0 THEN 1 ELSE 0 END) AS wins,
    SUM(CASE WHEN ets.team <> es.win_team AND es.win_team != 0 THEN 1 ELSE 0 END) AS defeats,

    ROUND(
            CASE WHEN COUNT(*) = 0 THEN 0
                 ELSE 100.0 * SUM(CASE WHEN ets.team = es.win_team AND es.win_team != 0 THEN 1 ELSE 0 END) / COUNT(*)
                END, 2) AS win_rate

FROM event_tennis_stats ets
         JOIN event_sport es ON ets.ev_id = es.ev_id

-- Aggregate opponent stats by ev_id and opposing team only once
         LEFT JOIN (
    SELECT
        ev_id,
        team,
        AVG(set_1_games_won) AS set_1_games_won,
        AVG(set_2_games_won) AS set_2_games_won,
        AVG(set_3_games_won) AS set_3_games_won,
        AVG(set_4_games_won) AS set_4_games_won,
        AVG(set_5_games_won) AS set_5_games_won
    FROM event_tennis_stats
    WHERE team != 0
    GROUP BY ev_id, team
) AS opp_stats ON ets.ev_id = opp_stats.ev_id AND ets.team <> opp_stats.team

WHERE es.finished = TRUE AND ets.team != 0
GROUP BY es.s_id, ets.u_id;
