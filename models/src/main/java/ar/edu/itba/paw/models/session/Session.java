package ar.edu.itba.paw.models.session;

import ar.edu.itba.paw.models.Sports;

import java.time.LocalDate;
import java.util.UUID;

public class Session {
    private final long s_id;
    private final Sports sport;
    private final UUID creator_ID;
    private String description;
    private String location;
    private LocalDate date_created;
    private int max_players;
    private int current_players;
    private String groupName;
    private boolean isPrivate;

    public LocalDate getDate_created() {
        return date_created;
    }

    public void setDate_created(LocalDate date_created) {
        this.date_created = date_created;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public UUID getCreator_ID() {
        return creator_ID;
    }

    public Sports getSport() {
        return sport;
    }

    public long getS_id() {
        return s_id;
    }
    public int getMax_players() {
        return max_players;
    }
    public void setMax_players(int max_players) {
        this.max_players = max_players;
    }
    public int getCurrent_players() {
        return current_players;
    }
    public void setCurrent_players(int current_players) {
        this.current_players = current_players;
    }
    public String getGroupName() {
        return groupName;
    }
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
    public boolean getIsPrivate() {
        return isPrivate;
    }
    public void setIsPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
    }

    public Session(UUID creator_ID, String description, String location, Sports sport, long s_id, LocalDate date_created, int max_players, int current_players, String groupName, boolean isPrivate) {
        this.creator_ID = creator_ID;
        this.description = description;
        this.location = location;
        this.sport = sport;
        this.s_id = s_id;
        this.date_created = date_created;
        this.max_players = max_players;
        this.current_players = current_players;
        this.groupName = groupName;
        this.isPrivate = isPrivate;
    }
}
