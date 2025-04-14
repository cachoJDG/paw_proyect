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


-- Estadísticas por evento en una sesión
CREATE TABLE IF NOT EXISTS event_futbol_stats (
    ev_id INT REFERENCES event_sport(ev_id),
    --s_id INT REFERENCES sport_session(s_id),
    u_id UUID REFERENCES user_accounts(u_id),
    goals INT DEFAULT 0,
    assists INT DEFAULT 0,
    team  INT DEFAULT 0,
    card_status VARCHAR(10), -- 'none', 'yellow', 'red'
    minutes_played INT DEFAULT 0, -- minutos en cancha
    PRIMARY KEY (ev_id, u_id)
    );

--Estadisticas por evento en una sesion de tenis opcion 1
CREATE TABLE IF NOT EXISTS  event_tennis_stats (
    ev_id INT REFERENCES event_sport(ev_id),
    u_id UUID REFERENCES user_accounts(u_id),
    games_won INT DEFAULT 0,
    games_lost INT DEFAULT 0,
    sets_won INT DEFAULT 0,
    sets_lost INT DEFAULT 0,
    aces INT DEFAULT 0,
    double_faults INT DEFAULT 0,
    PRIMARY KEY (ev_id, u_id)
);

-- Estadisticas por evento en una sesion de tenis opcion 2
CREATE TABLE IF NOT EXISTS event_tennis_stats_2 (
    ev_id INT REFERENCES event_sport(ev_id),
    u_id UUID REFERENCES user_accounts(u_id),
    number_of_set INT DEFAULT 0, --La idea es decir cuantos games hice en cada set diferencio por el set
    games_won INT DEFAULT 0,
    games_lost INT DEFAULT 0,
    set_won INT DEFAULT 0, -- 1 = set won, 0 = set lost
    aces INT DEFAULT 0,
    double_faults INT DEFAULT 0,
    tiebreak_points_won INT DEFAULT 0, --TENGO QUE CHEQUEAR Q SI PERDI LOS MISMOS GAMES QUE GANE CARGAR EL TIEBREAK
    tiebreak_points_lost INT DEFAULT 0,

    PRIMARY KEY (ev_id, u_id)
);

-- Vista mia general
CREATE OR REPLACE VIEW user_tennis_stats AS
SELECT
    ett.u_id,

    COUNT(*) AS total_sets_played,
    SUM(set_won) AS total_sets_won,
    COUNT(*) - SUM(set_won) AS total_sets_lost,

    SUM(tiebreak_points_won) AS total_tiebreak_points_won,
    SUM(tiebreak_points_lost) AS total_tiebreak_points_lost,


    SUM(games_won) AS total_games_won,
    SUM(games_lost) AS total_games_lost,

    SUM(aces) AS total_aces,
    SUM(double_faults) AS total_double_faults,

    ROUND(
            CASE
                WHEN COUNT(*) = 0 THEN 0
                ELSE 100.0 * SUM(set_won) / COUNT(*)
                END, 2
    ) AS winrate_percentage

FROM event_tennis_stats_2 ett
         JOIN event_sport es ON ett.ev_id = es.ev_id
GROUP BY ett.u_id;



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
         SELECT
             es.s_id,
             eft.u_id,
             SUM(eft.goals) AS goals,
             SUM(eft.assists) AS assists,
             SUM(eft.minutes_played) AS minutes_played,
             SUM(CASE WHEN eft.card_status = 'yellow' THEN 1 ELSE 0 END) AS yellow_cards,
             SUM(CASE WHEN eft.card_status = 'red' THEN 1 ELSE 0 END) AS red_cards,
             COUNT(*) AS participations,
             SUM(CASE WHEN es.win_team = eft.team THEN 1 ELSE 0 END) AS wins,
             SUM(CASE WHEN es.win_team <> eft.team THEN 1 ELSE 0 END) AS defeats,
             ROUND(
                     CASE
                         WHEN COUNT(*) = 0 THEN 0
                         ELSE 100.0 * SUM(CASE WHEN es.win_team = eft.team THEN 1 ELSE 0 END) / COUNT(*)
                         END, 2) AS winrate
         FROM event_futbol_stats eft
                  JOIN event_sport es ON eft.ev_id = es.ev_id
         GROUP BY es.s_id, eft.u_id
     ) AS sub
ORDER BY s_id, u_id;