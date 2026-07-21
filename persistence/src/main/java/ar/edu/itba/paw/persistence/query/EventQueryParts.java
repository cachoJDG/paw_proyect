package ar.edu.itba.paw.persistence.query;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class EventQueryParts implements QueryParts {
    private final String joins;
    private final String where;
    private final List<Object> parameters;

    @Override
    public String getJoins() {
        return joins;
    }

    @Override
    public String getWhere() {
        return where;
    }

    @Override
    public List<Object> getParameters() {
        return parameters;
    }

    public EventQueryParts(Long eventId, Long sessionId, UUID joinedBy, String startDate, String endDate, Boolean finished){
        StringBuilder joins = new StringBuilder();
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();


        if(joinedBy != null){
            joins.append(" left join event_futbol_stats efs on es.ev_id = efs.ev_id left join event_tennis_stats ets on es.ev_id = ets.ev_id ");
            where.append(" AND (efs.u_id = ? or ets.u_id = ?) ");
            params.add(joinedBy);
            params.add(joinedBy);
        }

        if(eventId != null){
            where.append(" AND es.ev_id = ? ");
            params.add(eventId);
        }
        if(sessionId != null){
            where.append(" AND es.s_id = ? ");
            params.add(sessionId);
        }
        if (startDate != null) {
            where.append(" AND es.scheduled_at >= ? ");
            params.add(LocalDate.parse(startDate).atStartOfDay());
        }
        if (endDate != null) {
            where.append(" AND es.scheduled_at <= ? ");
            params.add(LocalDate.parse(endDate).atTime(LocalTime.MAX));
        }
        if (finished != null) {
            if (finished) {
                where.append(" AND (es.finished = ? OR es.scheduled_at <= ?) ");
                params.add(true);
                params.add(LocalDateTime.now());
            } else {
                where.append(" AND es.finished = ? AND es.scheduled_at > ? ");
                params.add(false);
                params.add(LocalDateTime.now());
            }
        }
        this.joins = joins.toString();
        this.where = where.toString();
        this.parameters = params;
    }


}
