package ar.edu.itba.paw.models.session;

import ar.edu.itba.paw.models.Sports;

import java.time.LocalDate;
import java.util.UUID;

public class Session {
    private final long sId;
    private final Sports sport;
    private final UUID creatorID;
    private final String description;
    private final String location;
    private final LocalDate dateCreated;
    private final int maxPlayers;
    private final int currentPlayers;
    private final String groupName;
    private final boolean isPrivate;

    public LocalDate getDateCreated() {
        return dateCreated;
    }



    public String getLocation() {
        return location;
    }



    public String getDescription() {
        return description;
    }



    public UUID getCreatorID() {
        return creatorID;
    }

    public Sports getSport() {
        return sport;
    }

    public long getsId() {
        return sId;
    }
    public int getMaxPlayers() {
        return maxPlayers;
    }

    public int getCurrentPlayers() {
        return currentPlayers;
    }

    public String getGroupName() {
        return groupName;
    }

    public boolean getIsPrivate() {
        return isPrivate;
    }


    public Session(UUID creatorID, String description, String location, Sports sport, long sId, LocalDate dateCreated, int maxPlayers, int currentPlayers, String groupName, boolean isPrivate) {
        this.creatorID = creatorID;
        this.description = description;
        this.location = location;
        this.sport = sport;
        this.sId = sId;
        this.dateCreated = dateCreated;
        this.maxPlayers = maxPlayers;
        this.currentPlayers = currentPlayers;
        this.groupName = groupName;
        this.isPrivate = isPrivate;
    }
}
