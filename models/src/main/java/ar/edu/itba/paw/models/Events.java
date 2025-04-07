package ar.edu.itba.paw.models;

import java.util.UUID;

public class Events {
    private UUID ev_id;
    private UUID s_id;
    private String scheduled_at;
    private String location;
    private int max_participants;
    private int win_team; // 1 = Win team 1, 2 = Win team 2

    public UUID getEv_id() {
        return ev_id;
    }
    public void setEv_id(UUID ev_id) {
        this.ev_id = ev_id;
    }
    public UUID getS_id() {
        return s_id;
    }
    public String getScheduled_at() {
        return scheduled_at;
    }
    public void setScheduled_at(String scheduled_at) {
        this.scheduled_at = scheduled_at;
    }
    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }
    public int getMax_participants() {
        return max_participants;
    }
    public void setMax_participants(int max_participants) {
        this.max_participants = max_participants;
    }
    public int getWin_team() {
        return win_team;
    }
    public void setWin_team(int win_team) {
        this.win_team = win_team;
    }
    public Events(UUID ev_id, UUID s_id, String scheduled_at, String location, int max_participants, int win_team) {
        this.ev_id = ev_id;
        this.s_id = s_id;
        this.scheduled_at = scheduled_at;
        this.location = location;
        this.max_participants = max_participants;
        this.win_team = win_team;
    }


}
