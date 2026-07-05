package ar.edu.itba.paw.webapp.form.stats;

import ar.edu.itba.paw.models.Sports;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;


public sealed abstract class StatFormList permits FStatsFormList, TStatsFormList {


    @Min(value = 0, message = "{statFormList.winTeam.min}")
    @Max(value = 2, message = "{statFormList.winTeam.max}")
    private Integer winTeam;

    public Integer getWinTeam() {
        return winTeam;
    }
    public void setWinTeam(Integer winTeam) {
        this.winTeam = winTeam;
    }


    public static StatFormList forSport(Sports sport) {
        return switch (sport){
            case FOOTBALL -> new FStatsFormList();
            case TENNIS -> new TStatsFormList();
        };
    }
}
