package ar.edu.itba.paw.webapp.dto.events;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.event.EventStat;
import ar.edu.itba.paw.models.event.FootballEventStat;
import ar.edu.itba.paw.models.event.TennisEventStat;

public abstract class EventStatDetailDto {

        public static EventStatDetailDto fromEventStat(final EventStat eventStat, Sports sport) {
            if (eventStat == null) return null;

            if (sport == Sports.FOOTBALL) {
                return FootballStatDetailDto.fromFootballEventStat((FootballEventStat) eventStat);
            }
            else{
                return TennisStatDetailDto.fromTennisEventStat((TennisEventStat) eventStat);
            }
        }
}
