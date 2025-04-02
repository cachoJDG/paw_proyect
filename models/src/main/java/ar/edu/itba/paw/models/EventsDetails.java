package ar.edu.itba.paw.models;

public class EventsDetails {
    private String ev_id;
    private String s_id;
    private String scheduled_at;
    private String location;
    private short max_participants;
    private boolean win_team; // 1 = Win team 1, 2 = Win team 2

    public String getEv_id() {
        return ev_id;
    }
    public void setEv_id(String ev_id) {
        this.ev_id = ev_id;
    }
    public String getS_id() {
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
    public short getMax_participants() {
        return max_participants;
    }
    public void setMax_participants(short max_participants) {
        this.max_participants = max_participants;
    }
    public boolean getWin_team() {
        return win_team;
    }
    public void setWin_team(boolean win_team) {
        this.win_team = win_team;
    }
}
