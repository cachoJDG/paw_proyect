package ar.edu.itba.paw.models.event;

public class Events {

    /// TODO CAMEL CASE
    private long ev_id;
    private long s_id;
    private String scheduled_at;
    private String location;
    private int max_participants;
    private int participants;
    private int win_team;
    // 1 = Win team 1, 2 = Win team 2
    private boolean finished;
    private boolean alreadyUploaded;
    private boolean invalid;

    public Events() {


    }

    public boolean isAlreadyUploaded() {
        return alreadyUploaded;
    }
    public void setAlreadyUploaded(boolean alreadyUploaded) {
        this.alreadyUploaded = alreadyUploaded;
    }
    public void setS_id(long s_id) {
        this.s_id = s_id;
    }
    public long getEv_id() {
        return ev_id;
    }
    public void setEv_id(long ev_id) {
        this.ev_id = ev_id;
    }
    public long getS_id() {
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
    public int getParticipants() {
        return participants;
    }
    public void setParticipants(int participants) {
        this.participants = participants;
    }
    public boolean isFinished() {
        return finished;
    }
    public void setFinished(boolean finished) {
        this.finished = finished;
    }
    public boolean isInvalid() {
        return invalid;
    }

    public void setInvalid(boolean invalid) {
        this.invalid = invalid;
    }


    public Events(long ev_id, long s_id, String scheduled_at, String location, int max_participants, int win_team, int participants, boolean finished,  boolean alreadyUploaded,boolean invalid) {
        this.ev_id = ev_id;
        this.s_id = s_id;
        this.scheduled_at = scheduled_at;
        this.location = location;
        this.max_participants = max_participants;
        this.win_team = win_team;
        this.participants = participants;
        this.finished = finished;
        this.invalid = invalid;
        this.alreadyUploaded = alreadyUploaded;
    }

    @Override
    public String toString() {
        return "Events{" +
                "ev_id=" + ev_id +
                ", s_id=" + s_id +
                ", scheduled_at='" + scheduled_at + '\'' +
                ", location='" + location + '\'' +
                ", max_participants=" + max_participants +
                ", win_team=" + win_team +
                ", participants=" + participants +
                ", finished=" + finished +
                '}';
    }
}
