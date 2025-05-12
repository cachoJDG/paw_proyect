package ar.edu.itba.paw.models.event;

import java.util.UUID;

public abstract class EventStat {
    private final long evId;
    private final UUID uId;
    private final int team;

    protected EventStat(long evId, UUID uId, int team) {
        this.evId = evId;
        this.uId = uId;
        this.team = team;

    }
    @Override
    public String toString() {
        return "EventStat{" +
                "ev_id=" + evId +
                ", u_id=" + uId +
                ", team=" + team +
                '}';
    }

    public long getEvId() {
        return evId;
    }
    public UUID getuId() {
        return uId;
    }
    public int getTeam() {
        return team;
    }


}
