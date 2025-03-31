CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    username varchar(100)
);
-- Tabla principal de usuarios
CREATE TABLE IF NOT EXISTS user_accounts (
                                             u_id SERIAL PRIMARY KEY,
                                             firstname VARCHAR(50),
                                             lastname VARCHAR(50),
                                             birthdate DATE,
                                             mail VARCHAR(100) UNIQUE,
                                             password VARCHAR(100),
                                             gender VARCHAR(10),
                                             language VARCHAR(10),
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
                                             creator_id INT REFERENCES users(id),
                                             description TEXT,
                                             location VARCHAR(100),
                                             date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                             max_players INT DEFAULT 15
);
-- aca enrealidad deberia ser creator_id INT REFERENCES user_accounts(u_id)


-- Usuarios por sesión (relación muchos a muchos)
CREATE TABLE IF NOT EXISTS users_per_session (
                                                 s_id INT REFERENCES sport_session(s_id),
                                                 u_id INT REFERENCES users(id),
                                                -- u_id INT REFERENCES user_accounts(u_id),
                                                 PRIMARY KEY (s_id, u_id)
);




-- Estadísticas por evento en una sesión
CREATE TABLE IF NOT EXISTS event_futbol_stats (
                                                  ev_id SERIAL PRIMARY KEY,
                                                  s_id INT REFERENCES sport_session(s_id),
                                                  u_id INT REFERENCES user_accounts(u_id),
                                                  scheduled_at TIMESTAMP NOT NULL,
                                                  goals INT DEFAULT 0,
                                                  assists INT DEFAULT 0,
                                                  win_or_loss BOOLEAN, -- TRUE = Win, FALSE = Loss
                                                  card_status VARCHAR(10), -- 'none', 'yellow', 'red'
                                                  minutes_played INT DEFAULT 0 -- minutos en cancha
);

CREATE OR REPLACE VIEW user_futbol_stats AS
SELECT
    u_id,
    SUM(goals) AS goals,
    SUM(assists) AS assists,
    SUM(CASE WHEN win_or_loss = TRUE THEN 1 ELSE 0 END) AS wins,
    SUM(CASE WHEN win_or_loss = FALSE THEN 1 ELSE 0 END) AS defeats,
    SUM(CASE WHEN card_status = 'yellow' THEN 1 ELSE 0 END) AS yellow_cards,
    SUM(CASE WHEN card_status = 'red' THEN 1 ELSE 0 END) AS red_cards,
    ROUND(
            CASE
                WHEN COUNT(*) = 0 THEN 0
                ELSE 100.0 * SUM(CASE WHEN win_or_loss = TRUE THEN 1 ELSE 0 END) / COUNT(*)
                END,
            2) AS winrate
FROM event_futbol_stats
GROUP BY u_id;

CREATE OR REPLACE VIEW session_user_stats AS
SELECT *
FROM (
         SELECT
             s_id,
             u_id,
             SUM(goals) AS goals,
             SUM(assists) AS assists,
             SUM(minutes_played) AS minutes_played,
             SUM(CASE WHEN card_status = 'yellow' THEN 1 ELSE 0 END) AS yellow_cards,
             SUM(CASE WHEN card_status = 'red' THEN 1 ELSE 0 END) AS red_cards,
             COUNT(*) AS participations,
             SUM(CASE WHEN win_or_loss = TRUE THEN 1 ELSE 0 END) AS wins,
             SUM(CASE WHEN win_or_loss = FALSE THEN 1 ELSE 0 END) AS defeats,
             ROUND(
                     CASE
                         WHEN COUNT(*) = 0 THEN 0
                         ELSE 100.0 * SUM(CASE WHEN win_or_loss = TRUE THEN 1 ELSE 0 END) / COUNT(*)
                         END,
                     2) AS winrate
         FROM event_futbol_stats
         GROUP BY s_id, u_id
     ) AS sub
ORDER BY s_id, u_id;