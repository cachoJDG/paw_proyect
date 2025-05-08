package ar.edu.itba.paw.persistence.helper;

import ar.edu.itba.paw.persistence.PersistanceUtils;

import java.sql.SQLException;

public class FootballDatabaseHelper extends SportsDatabaseHelper{
    public FootballDatabaseHelper() {
        super("event_futbol_stats","sessionFootball_user_stats",
                (rs, rowNum) -> {
                    try {
                        return PersistanceUtils.getSessionFootballStatsFromRs(rs, rowNum);
                    } catch (SQLException e) {
                        try {
                            throw e;
                        } catch (SQLException ex) {
                            throw new RuntimeException(ex);
                        }
                    }
                },
                (rs, rowNum) -> {
                    /// TODO PREGUNTAR, esto es medio horrible el try catch, pero no encontre
                    /// otra manera de poder mandar la excepcion base de SQL, xq sino tengo que tirar
                    /// una runntime exception que no me da buena info de cual es el error
                    try {
                        return  PersistanceUtils.getFootballEventFromRs(rs, rowNum);
                    } catch (SQLException e) {
                        try {
                            throw e;
                        } catch (SQLException ex) {
                            throw new RuntimeException(ex);
                        }
                    }
                }
                );
    }
}
