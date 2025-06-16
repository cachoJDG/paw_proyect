package ar.edu.itba.paw.models.event;

public class TennisScore extends EventScore{
    private int set1Team1;
    private int set1Team2;
    private int set2Team1;
    private int set2Team2;
    private int set3Team1;
    private int set3Team2;
    private int set4Team1;
    private int set4Team2;
    private int set5Team1;
    private int set5Team2;


    private TennisScore(long eventId) {
        super(eventId);
    }


    public int getSet1Team1() { return set1Team1; }
    public int getSet1Team2() { return set1Team2; }
    public int getSet2Team1() { return set2Team1; }
    public int getSet2Team2() { return set2Team2; }
    public int getSet3Team1() { return set3Team1; }
    public int getSet3Team2() { return set3Team2; }
    public int getSet4Team1() { return set4Team1; }
    public int getSet4Team2() { return set4Team2; }
    public int getSet5Team1() { return set5Team1; }
    public int getSet5Team2() { return set5Team2; }

    public static Builder builder(long eventId) {
        return new Builder(eventId);
    }

    public static class Builder {
        private final TennisScore score;

        private Builder(long eventId) {
            this.score = new TennisScore(eventId);
        }

        public Builder withSet1(int team1, int team2) {
            score.set1Team1 = team1;
            score.set1Team2 = team2;
            return this;
        }

        public Builder withSet2(int team1, int team2) {
            score.set2Team1 = team1;
            score.set2Team2 = team2;
            return this;
        }

        public Builder withSet3(int team1, int team2) {
            score.set3Team1 = team1;
            score.set3Team2 = team2;
            return this;
        }

        public Builder withSet4(int team1, int team2) {
            score.set4Team1 = team1;
            score.set4Team2 = team2;
            return this;
        }

        public Builder withSet5(int team1, int team2) {
            score.set5Team1 = team1;
            score.set5Team2 = team2;
            return this;
        }

        public TennisScore build() {
            return score;
        }
    }
}