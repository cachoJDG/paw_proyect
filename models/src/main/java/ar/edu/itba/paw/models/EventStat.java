package ar.edu.itba.paw.models;

import java.util.UUID;

public abstract class EventStat {
    private long ev_id;
    private UUID u_id;
    private int team;
    private boolean already_uploaded;

    public EventStat(long ev_id, UUID u_id, int team, boolean already_uploaded) {
        this.ev_id = ev_id;
        this.u_id = u_id;
        this.team = team;
        this.already_uploaded = already_uploaded;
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
    public boolean isAlready_uploaded() {
        return already_uploaded;
    }
    public void setAlready_uploaded(boolean already_uploaded) {
        this.already_uploaded = already_uploaded;
    }

}
