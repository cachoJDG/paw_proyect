package ar.edu.itba.paw.models.profile;

public class ProfileFootballStats extends ProfileStats {


    private final int goals;
    private final int assists;
    private final int yellowCards;
    private final int redCards;
    private final int minutesPlayed;


    public ProfileFootballStats(int totalMatches, float winRate, int wins, int losses, int goals, int assists, int yellowCards, int redCards, int minutesPlayed) {
        super(totalMatches, winRate, wins, losses);
        this.goals = goals;
        this.assists = assists;
        this.yellowCards = yellowCards;
        this.redCards = redCards;
        this.minutesPlayed = minutesPlayed;
    }

    public int getGoals() {
        return goals;
    }



    public int getAssists() {
        return assists;
    }

    public int getYellowCards() {
        return yellowCards;
    }

    public int getRedCards() {
        return redCards;
    }

    public int getMinutesPlayed() {
        return minutesPlayed;
    }



}
