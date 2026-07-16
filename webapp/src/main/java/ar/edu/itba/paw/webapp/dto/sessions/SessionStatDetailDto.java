package ar.edu.itba.paw.webapp.dto.sessions;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.session.SessionFootballStats;
import ar.edu.itba.paw.models.session.SessionStats;
import ar.edu.itba.paw.models.session.SessionTennisStats;

public abstract class SessionStatDetailDto {

    public static SessionStatDetailDto fromSessionStat(final SessionStats sessionStats, Sports sport) {
        if (sessionStats == null) return null;

        if (sport == Sports.FOOTBALL) {
            return SessionFootballStatDetailDto.fromFootballSessionStat((SessionFootballStats) sessionStats);
        }
        else{
            return SessionTennisStatDetailDto.fromTennisSessionStat((SessionTennisStats) sessionStats);
        }
    }

}
