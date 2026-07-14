package ar.edu.itba.paw.models.event;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.util.UUID;


@Entity
@Table(name = "event_futbol_stats")
public class FootballEventStat extends EventStat {

    @Column(name = "goals")
    private int goals;

    @Column(name = "assists")
    private int assists;

    @Column(name = "card_status")
    private String cardStatus;

    @Column(name = "minutes_played")
    private int minutesPlayed;

    public FootballEventStat(long eventId, UUID userId, Integer goals, Integer assists, Integer team, String cardStatus, Integer minutesPlayed) {
        this(
                new Events(eventId),
                new User(userId),
                goals,
                assists,
                team,
                cardStatus,
                minutesPlayed
        );
    }

    public void setGoals(int goals) {
        this.goals = goals;
    }

    public void setAssists(int assists) {
        this.assists = assists;
    }

    public void setCardStatus(String cardStatus) {
        this.cardStatus = cardStatus;
    }

    public void setMinutesPlayed(int minutesPlayed) {
        this.minutesPlayed = minutesPlayed;
    }

    public FootballEventStat() {
    }

    public FootballEventStat(Events evId, User uId, int goals, int assists, int team, String cardStatus, int minutesPlayed) {

        super(evId, uId, team);
        this.goals = goals;
        this.assists = assists;
        this.cardStatus = cardStatus;
        this.minutesPlayed = minutesPlayed;

    }

    @Override
    public Sports getSports() {
        return Sports.FOOTBALL;
    }

    public int getGoals() {
        return goals;
    }

    public int getAssists() {
        return assists;
    }

    public String getCardStatus() {
        return cardStatus;
    }

    public int getMinutesPlayed() {
        return minutesPlayed;
    }

    @Override
    public String toString() {
        return "FootballEventStat{" +

                ", goals=" + goals +
                ", assists=" + assists +
                ", team=" + super.getTeam() +
                ", card_status='" + cardStatus + '\'' +
                ", minutes_played=" + minutesPlayed +
                '}';
    }
}
