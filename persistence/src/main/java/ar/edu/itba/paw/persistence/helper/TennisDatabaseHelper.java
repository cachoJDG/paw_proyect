package ar.edu.itba.paw.persistence.helper;

import ar.edu.itba.paw.persistence.PersistanceUtils;

import java.sql.SQLException;

public class TennisDatabaseHelper extends SportsDatabaseHelper{
    public TennisDatabaseHelper(){
        super(
                "sessionTennis_user_stats",
                "event_tennis_stats",
                (rs, rowNum) -> {
                    try {
                        return  PersistanceUtils.getSessionTennisStatsFromRs(rs, rowNum);
                    } catch (SQLException e) {
                        try {
                            throw e;
                        } catch (SQLException ex) {
                            throw new RuntimeException(ex);
                        }
                    }
                },
                (rs, rowNum) -> {
                    try {
                        return  PersistanceUtils.getTennisMatchFromRs(rs, rowNum);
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
