package ar.edu.itba.paw.models;

import java.util.UUID;

public abstract class EventStat {
    private long ev_id;
    private UUID u_id;
    private int team;

    public EventStat(long ev_id, UUID u_id, int team) {
        this.ev_id = ev_id;
        this.u_id = u_id;
        this.team = team;

    }

    @Override
    public String toString() {
        return "EventStat{" +
                "ev_id=" + ev_id +
                ", u_id=" + u_id +
                ", team=" + team +
                '}';
    }

    public long getEv_id() {
        return ev_id;
    }
    public void setEv_id(long ev_id) {
        this.ev_id = ev_id;
    }
    public UUID getU_id() {
        return u_id;
    }
    public void setU_id(UUID u_id) {
        this.u_id = u_id;
    }
    public int getTeam() {
        return team;
    }
    public void setTeam(int team) {
        this.team = team;
    }


}
