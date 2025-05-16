package ar.edu.itba.paw.models.event;


import javax.persistence.*;

@Entity
public class Events {

    /// TODO falta hacer

    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY) porque no le pongo esto y listo
    @SequenceGenerator(name = "event_seq_gen", sequenceName = "event_sport_ev_id_seq", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "event_seq_gen")
    @Column(name = "ev_id")
    private long evId;



    private final long sId;
    private final String scheduledAt;
    private final String location;
    private final int maxParticipants;
    private final int participants;
    private final int winTeam;
    // 1 = Win team 1, 2 = Win team 2
    private final boolean finished;
    private final boolean alreadyUploaded;
    private final boolean invalid;


    public boolean isAlreadyUploaded() {
        return alreadyUploaded;
    }

    public long getEvId() {
        return evId;
    }
    public long getsId() {
        return sId;
    }
    public String getScheduledAt() {
        return scheduledAt;
    }

    public String getLocation() {
        return location;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public int getWinTeam() {
        return winTeam;
    }

    public int getParticipants() {
        return participants;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isInvalid() {
        return invalid;
    }

    


    public Events(long evId, long sId, String scheduledAt, String location, int maxParticipants, int winTeam, int participants, boolean finished, boolean alreadyUploaded, boolean invalid) {
        this.evId = evId;
        this.sId = sId;
        this.scheduledAt = scheduledAt;
        this.location = location;
        this.maxParticipants = maxParticipants;
        this.winTeam = winTeam;
        this.participants = participants;
        this.finished = finished;
        this.invalid = invalid;
        this.alreadyUploaded = alreadyUploaded;
    }

    @Override
    public String toString() {
        return "Events{" +
                "ev_id=" + evId +
                ", s_id=" + sId +
                ", scheduled_at='" + scheduledAt + '\'' +
                ", location='" + location + '\'' +
                ", max_participants=" + maxParticipants +
                ", win_team=" + winTeam +
                ", participants=" + participants +
                ", finished=" + finished +
                '}';
    }
}
