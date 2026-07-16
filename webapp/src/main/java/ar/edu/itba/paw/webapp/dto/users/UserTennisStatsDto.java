package ar.edu.itba.paw.webapp.dto.users;


import ar.edu.itba.paw.models.profile.ProfileStats;
import ar.edu.itba.paw.models.profile.ProfileTennisStats;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class UserTennisStatsDto {
    private int totalMatches;
    private float winRate;
    private int wins;
    private int losses;

    private  int aces;
    private  int doubleFaults;
    private int gamesWon;
    private int gamesLost;
    private int setsWon;
    private int setsLost;

    private final Map<String, URI> links = new HashMap<>();

    public UserTennisStatsDto() {

    }

    public static Function<ProfileStats, UserTennisStatsDto> mapper(final UriInfo uriInfo) {
        return stats -> fromProfileStats(stats, uriInfo);
    }
    public static UserTennisStatsDto fromProfileStats(final ProfileStats stats, final UriInfo uriInfo) {
        final UserTennisStatsDto statsDto = new UserTennisStatsDto();

        if (stats == null) return statsDto;
        statsDto.totalMatches = stats.getTotalMatches();
        statsDto.winRate = stats.getWinRate();
        statsDto.wins = stats.getWins();
        statsDto.losses = stats.getLosses();

        if (stats.getUser() != null && stats.getUser().getuId() != null) {
            statsDto.links.put("self", UserUriUtils.getTennisUserStatsUri(uriInfo, stats.getUser().getuId()));
        }

        ProfileTennisStats aux = stats instanceof ProfileTennisStats ? (ProfileTennisStats) stats : null;
        if (aux != null) {
            statsDto.aces = aux.getAces();
            statsDto.doubleFaults = aux.getDoubleFaults();
            statsDto.gamesWon = aux.getGamesWon();
            statsDto.gamesLost = aux.getGamesLost();
            statsDto.setsWon = aux.getSetsWon();
            statsDto.setsLost = aux.getSetsLost();
        }
        return statsDto;
    }


    public int getTotalMatches() {
        return totalMatches;
    }

    public void setTotalMatches(int totalMatches) {
        this.totalMatches = totalMatches;
    }

    public float getWinRate() {
        return winRate;
    }

    public void setWinRate(float winRate) {
        this.winRate = winRate;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getLosses() {
        return losses;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }

    public int getAces() {
        return aces;
    }

    public void setAces(int aces) {
        this.aces = aces;
    }

    public int getDoubleFaults() {
        return doubleFaults;
    }

    public void setDoubleFaults(int doubleFaults) {
        this.doubleFaults = doubleFaults;
    }

    public int getGamesWon() {
        return gamesWon;
    }

    public void setGamesWon(int gamesWon) {
        this.gamesWon = gamesWon;
    }

    public int getGamesLost() {
        return gamesLost;
    }

    public void setGamesLost(int gamesLost) {
        this.gamesLost = gamesLost;
    }

    public int getSetsWon() {
        return setsWon;
    }

    public void setSetsWon(int setsWon) {
        this.setsWon = setsWon;
    }

    public int getSetsLost() {
        return setsLost;
    }

    public void setSetsLost(int setsLost) {
        this.setsLost = setsLost;
    }

    public Map<String, URI> getLinks() {
        return links;
    }
}
