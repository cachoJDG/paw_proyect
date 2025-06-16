package ar.edu.itba.paw.models.event;

import java.util.Objects;

public class FootballScore extends EventScore {
    private int scoreTeam1;
    private int scoreTeam2;

    public FootballScore(long eventId,int scoreTeam1, int scoreTeam2) {
        super(eventId);
        this.scoreTeam1 = scoreTeam1;
        this.scoreTeam2 = scoreTeam2;
    }

    public int getScoreTeam1() {
        return scoreTeam1;
    }

    public void setScoreTeam1(int scoreTeam1) {
        this.scoreTeam1 = scoreTeam1;
    }

    public int getScoreTeam2() {
        return scoreTeam2;
    }

    public void setScoreTeam2(int scoreTeam2) {
        this.scoreTeam2 = scoreTeam2;
    }


}
