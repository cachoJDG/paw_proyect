package ar.edu.itba.paw.webapp.form.rest.stats;

import ar.edu.itba.paw.models.Sports;


public sealed abstract class StatFormList permits FStatsFormList, TStatsFormList {


    private int winTeam;

    public int getWinTeam() {
        return winTeam;
    }
    public void setWinTeam(int winTeam) {
        this.winTeam = winTeam;
    }


    public static StatFormList forSport(Sports sport) {
        return switch (sport){
            case FOOTBALL -> new FStatsFormList();
            case TENNIS -> new TStatsFormList();
        };
    }
}
