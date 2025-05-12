package ar.edu.itba.paw.persistence.helper;

import ar.edu.itba.paw.persistence.PersistanceUtils;

import java.sql.SQLException;

public non-sealed class FootballDatabaseHelper extends SportsDatabaseHelper{
    public FootballDatabaseHelper() {
        super("event_futbol_stats",
                "sessionFootball_user_stats",
                "user_futbol_stats",
                PersistanceUtils::getSessionFootballStatsFromRs,
                PersistanceUtils::getFootballEventFromRs,
                PersistanceUtils::getProfileFootballStatsFromRs
        );
    }
}
