package ar.edu.itba.paw.models;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

public class Session {
    private final long s_id;
    private final Sports sport;
    private final UUID creator_ID;
    private String description;
    private String location;
    private LocalDate date_created;
    private short max_players;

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
    public short getMax_players() {
        return max_players;
    }
    public void setMax_players(short max_players) {
        this.max_players = max_players;
    }

    public Session(UUID creator_ID, String description, String location, Sports sport, long s_id, LocalDate date_created, short max_players) {
        this.creator_ID = creator_ID;
        this.description = description;
        this.location = location;
        this.sport = sport;
        this.s_id = s_id;
        this.date_created = date_created;
        this.max_players = max_players;
    }
}
