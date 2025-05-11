package ar.edu.itba.paw.models.event;

import java.util.UUID;

public abstract class EventStat {
    private long evId;
    private UUID uId;
    private int team;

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
    public void setEvId(long evId) {
        this.evId = evId;
    }
    public UUID getuId() {
        return uId;
    }
    public void setuId(UUID uId) {
        this.uId = uId;
    }
    public int getTeam() {
        return team;
    }
    public void setTeam(int team) {
        this.team = team;
    }


}
