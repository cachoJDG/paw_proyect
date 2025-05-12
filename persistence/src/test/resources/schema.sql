
DROP VIEW IF EXISTS sessionTennis_user_stats;
DROP VIEW IF EXISTS sessionFootball_user_stats;
DROP VIEW IF EXISTS user_futbol_stats;

DROP TABLE IF EXISTS event_tennis_stats;
DROP TABLE IF EXISTS event_futbol_stats;
DROP TABLE IF EXISTS event_sport;
DROP TABLE IF EXISTS users_per_session;
DROP TABLE IF EXISTS sport_session;
DROP TABLE IF EXISTS images;
DROP TABLE IF EXISTS user_accounts;


-- User accounts table
CREATE TABLE user_accounts (
                               u_id UUID DEFAULT UUID() PRIMARY KEY,
                               firstname VARCHAR(50),
                               lastname VARCHAR(50),
                               mail VARCHAR(100) NOT NULL UNIQUE,
                               password VARCHAR(100),
                               u_language VARCHAR(10),
                               is_guest BOOLEAN DEFAULT FALSE,
                               is_verified BOOLEAN DEFAULT FALSE,
                               image_id INTEGER
);

-- Images table
CREATE TABLE images (
                        image_id INTEGER IDENTITY PRIMARY KEY,
                        content BLOB NOT NULL,
                        uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sport session table
CREATE TABLE sport_session (
                               s_id INTEGER IDENTITY PRIMARY KEY,
                               sport VARCHAR(50),
                               creator_id UUID,
                               description CLOB,
                               max_participants INTEGER DEFAULT 20,
                               date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               location VARCHAR(100),
                               image_id INTEGER,
                               group_name VARCHAR(50),
                               is_private BOOLEAN DEFAULT FALSE,
                                   FOREIGN KEY (creator_id) REFERENCES user_accounts(u_id),
                               FOREIGN KEY (image_id) REFERENCES images(image_id)
);

-- Join table: users per session
CREATE TABLE users_per_session (
                                   s_id INTEGER,
                                   u_id UUID,
                                   PRIMARY KEY (s_id, u_id),
                                   FOREIGN KEY (s_id) REFERENCES sport_session(s_id),
                                   FOREIGN KEY (u_id) REFERENCES user_accounts(u_id)
);

-- Event sport table
CREATE TABLE event_sport (
                             ev_id INTEGER IDENTITY PRIMARY KEY,
                             s_id INTEGER,
                             scheduled_at TIMESTAMP NOT NULL,
                             location VARCHAR(100),
                             max_participants INTEGER DEFAULT 10,
                             win_team INTEGER,
                             finished BOOLEAN DEFAULT FALSE,
                             already_uploaded BOOLEAN DEFAULT FALSE,
                             invalid_event BOOLEAN DEFAULT FALSE,
                             FOREIGN KEY (s_id) REFERENCES sport_session(s_id)
);

-- Tennis statistics per event
CREATE TABLE event_tennis_stats (
                                    ev_id INTEGER,
                                    u_id UUID,
                                    set_1_games_won INTEGER DEFAULT 0,
                                    set_2_games_won INTEGER DEFAULT 0,
                                    set_3_games_won INTEGER DEFAULT 0,
                                    set_4_games_won INTEGER DEFAULT 0,
                                    set_5_games_won INTEGER DEFAULT 0,
                                    aces INTEGER DEFAULT 0,
                                    double_faults INTEGER DEFAULT 0,
                                    team INTEGER DEFAULT 0,
                                    PRIMARY KEY (ev_id, u_id),
                                    FOREIGN KEY (ev_id) REFERENCES event_sport(ev_id),
                                    FOREIGN KEY (u_id) REFERENCES user_accounts(u_id)
);

-- Football statistics per event
CREATE TABLE event_futbol_stats (
                                    ev_id INTEGER,
                                    u_id UUID,
                                    goals INTEGER DEFAULT 0,
                                    assists INTEGER DEFAULT 0,
                                    team INTEGER DEFAULT 0,
                                    card_status VARCHAR(10),
                                    minutes_played INTEGER DEFAULT 0,
                                    PRIMARY KEY (ev_id, u_id),
                                    FOREIGN KEY (ev_id) REFERENCES event_sport(ev_id),
                                    FOREIGN KEY (u_id) REFERENCES user_accounts(u_id)
);

-- Views for aggregated stats
CREATE VIEW user_futbol_stats AS
SELECT
    eft.u_id,
    SUM(eft.goals) AS goals,
    SUM(eft.assists) AS assists,
    SUM(CASE WHEN es.win_team = eft.team THEN 1 ELSE 0 END) AS wins,
    SUM(CASE WHEN es.win_team <> eft.team THEN 1 ELSE 0 END) AS defeats,
    SUM(CASE WHEN eft.card_status = 'yellow' THEN 1 ELSE 0 END) AS yellow_cards,
    SUM(CASE WHEN eft.card_status = 'red' THEN 1 ELSE 0 END) AS red_cards,
    CASE WHEN COUNT(*) = 0 THEN 0 ELSE ROUND(100.0 * SUM(CASE WHEN es.win_team = eft.team THEN 1 ELSE 0 END) / COUNT(*), 2) END AS win_rate
FROM event_futbol_stats eft
         JOIN event_sport es ON eft.ev_id = es.ev_id
GROUP BY eft.u_id;

CREATE VIEW sessionFootball_user_stats AS
SELECT
    es.s_id,
    eft.u_id,
    SUM(eft.goals) AS goals,
    SUM(eft.assists) AS assists,
    SUM(eft.minutes_played) AS minutes_played,
    SUM(CASE WHEN eft.card_status = 'yellow' THEN 1 ELSE 0 END) AS yellow_cards,
    SUM(CASE WHEN eft.card_status = 'red' THEN 1 ELSE 0 END) AS red_cards,
    COUNT(*) AS participations,
    SUM(CASE WHEN eft.team = es.win_team THEN 1 ELSE 0 END) AS wins,
    SUM(CASE WHEN eft.team <> es.win_team THEN 1 ELSE 0 END) AS defeats,
    CASE WHEN COUNT(*) = 0 THEN 0 ELSE ROUND(100.0 * SUM(CASE WHEN eft.team = es.win_team THEN 1 ELSE 0 END) / COUNT(*), 2) END AS win_rate
FROM event_futbol_stats eft
         JOIN event_sport es ON eft.ev_id = es.ev_id
WHERE es.finished = TRUE AND eft.team <> 0
GROUP BY es.s_id, eft.u_id;

CREATE VIEW sessionTennis_user_stats AS
SELECT
    es.s_id,
    ets.u_id,
    SUM(
            COALESCE(ets.set_1_games_won, 0)
                + COALESCE(ets.set_2_games_won, 0)
                + COALESCE(ets.set_3_games_won, 0)
                + COALESCE(ets.set_4_games_won, 0)
                + COALESCE(ets.set_5_games_won, 0)
    ) AS games_won,
    SUM(
            COALESCE(opp.set_1_games_won, 0)
                + COALESCE(opp.set_2_games_won, 0)
                + COALESCE(opp.set_3_games_won, 0)
                + COALESCE(opp.set_4_games_won, 0)
                + COALESCE(opp.set_5_games_won, 0)
    ) AS games_lost,
    SUM(
            (CASE WHEN COALESCE(ets.set_1_games_won, -1) > COALESCE(opp.set_1_games_won, -1) THEN 1 ELSE 0 END)
                + (CASE WHEN COALESCE(ets.set_2_games_won, -1) > COALESCE(opp.set_2_games_won, -1) THEN 1 ELSE 0 END)
                + (CASE WHEN COALESCE(ets.set_3_games_won, -1) > COALESCE(opp.set_3_games_won, -1) THEN 1 ELSE 0 END)
                + (CASE WHEN COALESCE(ets.set_4_games_won, -1) > COALESCE(opp.set_4_games_won, -1) THEN 1 ELSE 0 END)
                + (CASE WHEN COALESCE(ets.set_5_games_won, -1) > COALESCE(opp.set_5_games_won, -1) THEN 1 ELSE 0 END)
    ) AS sets_won,
    SUM(
            (CASE WHEN COALESCE(opp.set_1_games_won, -1) > COALESCE(ets.set_1_games_won, -1) THEN 1 ELSE 0 END)
                + (CASE WHEN COALESCE(opp.set_2_games_won, -1) > COALESCE(ets.set_2_games_won, -1) THEN 1 ELSE 0 END)
                + (CASE WHEN COALESCE(opp.set_3_games_won, -1) > COALESCE(ets.set_3_games_won, -1) THEN 1 ELSE 0 END)
                + (CASE WHEN COALESCE(opp.set_4_games_won, -1) > COALESCE(ets.set_4_games_won, -1) THEN 1 ELSE 0 END)
                + (CASE WHEN COALESCE(opp.set_5_games_won, -1) > COALESCE(ets.set_5_games_won, -1) THEN 1 ELSE 0 END)
    ) AS sets_lost,
    SUM(ets.aces)          AS aces,
    SUM(ets.double_faults) AS double_faults,
    COUNT(*)               AS participations,
    SUM(CASE WHEN ets.team = es.win_team THEN 1 ELSE 0 END) AS wins,
    SUM(CASE WHEN ets.team <> es.win_team THEN 1 ELSE 0 END) AS defeats,
    CASE WHEN COUNT(*) = 0
             THEN 0
         ELSE ROUND(
                 100.0 * SUM(CASE WHEN ets.team = es.win_team THEN 1 ELSE 0 END)
                     / COUNT(*)
             , 2)
        END AS win_rate
FROM event_tennis_stats ets
         JOIN event_sport es
              ON ets.ev_id = es.ev_id
         JOIN event_tennis_stats opp
              ON ets.ev_id = opp.ev_id
                  AND ets.u_id  <> opp.u_id
WHERE es.finished = TRUE
  AND ets.team    <> 0
GROUP BY es.s_id, ets.u_id;



CREATE TABLE mail_verification_requests (
                                            u_id UUID,
                                            verification_code UUID PRIMARY KEY,
                                            expires_at TIMESTAMP NOT NULL,
                                            FOREIGN KEY (u_id) REFERENCES user_accounts(u_id)
                                                ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE session_requests (
                                  s_id INTEGER,
                                  u_id UUID,
                                  PRIMARY KEY (s_id, u_id),
                                  FOREIGN KEY (s_id) REFERENCES sport_session(s_id) ON DELETE CASCADE,
                                  FOREIGN KEY (u_id) REFERENCES user_accounts(u_id) ON DELETE CASCADE
);