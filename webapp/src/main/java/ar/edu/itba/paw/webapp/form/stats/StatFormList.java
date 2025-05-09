package ar.edu.itba.paw.webapp.form.stats;

import ar.edu.itba.paw.models.Sports;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;

public sealed abstract class StatFormList permits FStatsFormList, TStatsFormList {


    @Min(0)
    @Max(2)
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
