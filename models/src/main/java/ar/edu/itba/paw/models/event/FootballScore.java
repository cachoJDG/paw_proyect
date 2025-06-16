package ar.edu.itba.paw.models.event;

import java.util.Objects;

public class FootballScore {
    private int scoreTeam1;
    private int scoreTeam2;

    public FootballScore(int scoreTeam1, int scoreTeam2) {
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

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof FootballScore that)) return false;
        return getScoreTeam1() == that.getScoreTeam1() && getScoreTeam2() == that.getScoreTeam2();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getScoreTeam1(), getScoreTeam2());
    }
}
