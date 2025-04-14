-- Tabla principal de usuarios
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS user_accounts (
    u_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    firstname VARCHAR(50),
    lastname VARCHAR(50),
    birthdate DATE,
    mail VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100),
    gender VARCHAR(10),
    u_language VARCHAR(10),
    image_id INT -- Referencia a la tabla de imágenes (sin FOREIGN KEY por pauta)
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
    current_participants INT DEFAULT 1,
    date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    location VARCHAR(100)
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
    win_team INT -- 1 = Win team 1, 2 = Win team 2
    );
-- Estadisticas por evento en una sesion de tenis
CREATE TABLE IF NOT EXISTS event_tennis_stats (
    ev_id INT REFERENCES event_sport(ev_id),
    u_id UUID REFERENCES user_accounts(u_id),
    set_1_games_won INT DEFAULT null,
    set_2_games_won INT DEFAULT null,
    set_3_games_won INT DEFAULT null,
    set_4_games_won INT DEFAULT null,
    set_5_games_won INT DEFAULT null,
    aces INT DEFAULT 0,
    double_faults INT DEFAULT 0,
    tiebrake_points_won INT DEFAULT 0,
    team INT DEFAULT 0,
    PRIMARY KEY (ev_id, u_id)
    );

-- Vista mia general
CREATE OR REPLACE VIEW user_tennis_stats AS
SELECT
    ets.u_id,

    -- Total sets played = count non-null set entries
    SUM(
            (ets.set_1_games_won IS NOT NULL)::int +
            (ets.set_2_games_won IS NOT NULL)::int +
            (ets.set_3_games_won IS NOT NULL)::int +
            (ets.set_4_games_won IS NOT NULL)::int +
            (ets.set_5_games_won IS NOT NULL)::int
    ) AS total_sets_played,

    -- Total games won
    SUM(
            COALESCE(ets.set_1_games_won, 0) +
            COALESCE(ets.set_2_games_won, 0) +
            COALESCE(ets.set_3_games_won, 0) +
            COALESCE(ets.set_4_games_won, 0) +
            COALESCE(ets.set_5_games_won, 0)
    ) AS total_games_won,

    -- Total games lost (from opponent)
    SUM(
            COALESCE(opp.set_1_games_won, 0) +
            COALESCE(opp.set_2_games_won, 0) +
            COALESCE(opp.set_3_games_won, 0) +
            COALESCE(opp.set_4_games_won, 0) +
            COALESCE(opp.set_5_games_won, 0)
    ) AS total_games_lost,

    -- Total sets won (player's set > opponent's)
    SUM(
            (COALESCE(ets.set_1_games_won, -1) > COALESCE(opp.set_1_games_won, -1))::int +
            (COALESCE(ets.set_2_games_won, -1) > COALESCE(opp.set_2_games_won, -1))::int +
            (COALESCE(ets.set_3_games_won, -1) > COALESCE(opp.set_3_games_won, -1))::int +
            (COALESCE(ets.set_4_games_won, -1) > COALESCE(opp.set_4_games_won, -1))::int +
            (COALESCE(ets.set_5_games_won, -1) > COALESCE(opp.set_5_games_won, -1))::int
    ) AS total_sets_won,

    -- Sets lost = sets played - sets won
    SUM(
            (ets.set_1_games_won IS NOT NULL)::int +
            (ets.set_2_games_won IS NOT NULL)::int +
            (ets.set_3_games_won IS NOT NULL)::int +
            (ets.set_4_games_won IS NOT NULL)::int +
            (ets.set_5_games_won IS NOT NULL)::int
    ) -
    SUM(
            (COALESCE(ets.set_1_games_won, -1) > COALESCE(opp.set_1_games_won, -1))::int +
            (COALESCE(ets.set_2_games_won, -1) > COALESCE(opp.set_2_games_won, -1))::int +
            (COALESCE(ets.set_3_games_won, -1) > COALESCE(opp.set_3_games_won, -1))::int +
            (COALESCE(ets.set_4_games_won, -1) > COALESCE(opp.set_4_games_won, -1))::int +
            (COALESCE(ets.set_5_games_won, -1) > COALESCE(opp.set_5_games_won, -1))::int
    ) AS total_sets_lost,

    -- Tiebreaks
    SUM(ets.tiebrake_points_won) AS total_tiebreak_points_won,
    SUM(opp.tiebrake_points_won) AS total_tiebreak_points_lost,

    -- Aces / Faults
    SUM(ets.aces) AS total_aces,
    SUM(ets.double_faults) AS total_double_faults,

    -- Winrate based on team match result
    ROUND(
            100.0 * SUM(CASE WHEN ets.team = es.win_team THEN 1 ELSE 0 END)::numeric
                / NULLIF(COUNT(*), 0), 2
    ) AS winrate_percentage

FROM event_tennis_stats ets
         JOIN event_sport es ON ets.ev_id = es.ev_id
         JOIN event_tennis_stats opp ON ets.ev_id = opp.ev_id AND ets.u_id <> opp.u_id

GROUP BY ets.u_id;


-- Estadísticas por evento en una sesión
CREATE TABLE IF NOT EXISTS event_futbol_stats (
    ev_id INT REFERENCES event_sport(ev_id),
    s_id INT REFERENCES sport_session(s_id),
    u_id UUID REFERENCES user_accounts(u_id),
    goals INT DEFAULT 0,
    assists INT DEFAULT 0,
    team  INT DEFAULT 0,
    card_status VARCHAR(10), -- 'none', 'yellow', 'red'
    minutes_played INT DEFAULT 0, -- minutos en cancha
    PRIMARY KEY (ev_id, u_id)
);

CREATE OR REPLACE VIEW user_futbol_stats AS
SELECT
    eft.u_id,
    SUM(eft.goals) AS goals,
    SUM(eft.assists) AS assists,
    SUM(CASE WHEN es.win_team = eft.team THEN 1 ELSE 0 END) AS wins,
    SUM(CASE WHEN es.win_team <> eft.team THEN 1 ELSE 0 END) AS defeats,
    SUM(CASE WHEN eft.card_status = 'yellow' THEN 1 ELSE 0 END) AS yellow_cards,
    SUM(CASE WHEN eft.card_status = 'red' THEN 1 ELSE 0 END) AS red_cards,
    ROUND(
            CASE
                WHEN COUNT(*) = 0 THEN 0
                ELSE 100.0 * SUM(CASE WHEN es.win_team = eft.team THEN 1 ELSE 0 END) / COUNT(*)
                END, 2) AS winrate
FROM event_futbol_stats eft
         JOIN event_sport es ON eft.ev_id = es.ev_id
GROUP BY eft.u_id;

CREATE OR REPLACE VIEW session_user_stats AS
SELECT *
FROM (
         -- === FÚTBOL STATS ===
         SELECT
             es.s_id,
             eft.u_id,
             'futbol'::TEXT AS sport,

             SUM(eft.goals) AS goals,
             SUM(eft.assists) AS assists,
             SUM(eft.minutes_played) AS minutes_played,
             SUM(CASE WHEN eft.card_status = 'yellow' THEN 1 ELSE 0 END) AS yellow_cards,
             SUM(CASE WHEN eft.card_status = 'red' THEN 1 ELSE 0 END) AS red_cards,

             0 AS games_won,
             0 AS games_lost,
             0 AS sets_won,
             0 AS sets_lost,
             0 AS tiebreak_points_won,
             0 AS tiebreak_points_lost,
             0 AS aces,
             0 AS double_faults,

             COUNT(*) AS participations,
             SUM(CASE WHEN eft.team = es.win_team THEN 1 ELSE 0 END) AS wins,
             SUM(CASE WHEN eft.team <> es.win_team THEN 1 ELSE 0 END) AS defeats,

             ROUND(
                     CASE
                         WHEN COUNT(*) = 0 THEN 0
                         ELSE 100.0 * SUM(CASE WHEN eft.team = es.win_team THEN 1 ELSE 0 END) / COUNT(*)
                         END, 2
             ) AS winrate

         FROM event_futbol_stats eft
                  JOIN event_sport es ON eft.ev_id = es.ev_id
         GROUP BY es.s_id, eft.u_id

         UNION ALL

         -- === TENNIS STATS ===
         SELECT
             es.s_id,
             ets.u_id,
             'tenis'::TEXT AS sport,

             0 AS goals,
             0 AS assists,
             0 AS minutes_played,
             0 AS yellow_cards,
             0 AS red_cards,

             -- Tennis-specific
             SUM(
                     COALESCE(ets.set_1_games_won, 0) +
                     COALESCE(ets.set_2_games_won, 0) +
                     COALESCE(ets.set_3_games_won, 0) +
                     COALESCE(ets.set_4_games_won, 0) +
                     COALESCE(ets.set_5_games_won, 0)
             ) AS games_won,

             SUM(
                     COALESCE(opp.set_1_games_won, 0) +
                     COALESCE(opp.set_2_games_won, 0) +
                     COALESCE(opp.set_3_games_won, 0) +
                     COALESCE(opp.set_4_games_won, 0) +
                     COALESCE(opp.set_5_games_won, 0)
             ) AS games_lost,

             SUM(
                     (COALESCE(ets.set_1_games_won, -1) > COALESCE(opp.set_1_games_won, -1))::int +
                     (COALESCE(ets.set_2_games_won, -1) > COALESCE(opp.set_2_games_won, -1))::int +
                     (COALESCE(ets.set_3_games_won, -1) > COALESCE(opp.set_3_games_won, -1))::int +
                     (COALESCE(ets.set_4_games_won, -1) > COALESCE(opp.set_4_games_won, -1))::int +
                     (COALESCE(ets.set_5_games_won, -1) > COALESCE(opp.set_5_games_won, -1))::int
             ) AS sets_won,

             SUM(
                     (COALESCE(opp.set_1_games_won, -1) > COALESCE(ets.set_1_games_won, -1))::int +
                     (COALESCE(opp.set_2_games_won, -1) > COALESCE(ets.set_2_games_won, -1))::int +
                     (COALESCE(opp.set_3_games_won, -1) > COALESCE(ets.set_3_games_won, -1))::int +
                     (COALESCE(opp.set_4_games_won, -1) > COALESCE(ets.set_4_games_won, -1))::int +
                     (COALESCE(opp.set_5_games_won, -1) > COALESCE(ets.set_5_games_won, -1))::int
             ) AS sets_lost,

             SUM(ets.tiebrake_points_won) AS tiebreak_points_won,
             SUM(opp.tiebrake_points_won) AS tiebreak_points_lost,
             SUM(ets.aces) AS aces,
             SUM(ets.double_faults) AS double_faults,

             COUNT(*) AS participations,
             SUM(CASE WHEN ets.team = es.win_team THEN 1 ELSE 0 END) AS wins,
             SUM(CASE WHEN ets.team <> es.win_team THEN 1 ELSE 0 END) AS defeats,

             ROUND(
                     CASE
                         WHEN COUNT(*) = 0 THEN 0
                         ELSE 100.0 * SUM(CASE WHEN ets.team = es.win_team THEN 1 ELSE 0 END) / COUNT(*)
                         END, 2
             ) AS winrate

         FROM event_tennis_stats ets
                  JOIN event_sport es ON ets.ev_id = es.ev_id
                  JOIN event_tennis_stats opp ON ets.ev_id = opp.ev_id AND ets.u_id <> opp.u_id
         GROUP BY es.s_id, ets.u_id
     ) AS sub
ORDER BY s_id, u_id;