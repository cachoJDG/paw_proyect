package ar.edu.itba.paw.webapp.form.rest;

import ar.edu.itba.paw.models.Location;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.webapp.form.annotations.LocationConstraint;
import ar.edu.itba.paw.webapp.form.annotations.SportCheckForFilterForm;
import ar.edu.itba.paw.webapp.form.annotations.ValidDate;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.QueryParam;
import java.util.UUID;

public class SessionFilterForm {

    @QueryParam("location")
    @LocationConstraint()
    private String location;

    @QueryParam("groupName")
    private String groupName;

    @QueryParam("startDate")
    @ValidDate
    private String startDate;

    @QueryParam("endDate")
    @ValidDate
    private String endDate;

    @QueryParam("sport")
    @SportCheckForFilterForm
    private String sport;

    @QueryParam("ownedBy")
    private UUID ownedBy;

    @QueryParam("joinedBy")
    private UUID joinedBy;

    @QueryParam("friendsOf")
    private UUID friendsOf;

    @QueryParam("withRequestsFrom")
    private UUID withRequestsFrom;

    @QueryParam("withInvitationsTo")
    private UUID withInvitationsTo;

    @QueryParam("isPrivate")
    @DefaultValue("false")
    private boolean isPrivate;

    // Paginación única y estándar
    @QueryParam("page")
    @DefaultValue("1")
    @Min(value = 1, message = "{filterForm.page.invalid}")
    private Integer page;

    @QueryParam("pageSize")
    @DefaultValue("18")
    @Min(value = 1, message = "{filterForm.pageSize.invalid.min}") @Max(value = 30, message = "{filterForm.pageSize.invalid.max}")
    private Integer pageSize;

    public SessionFilterForm() {

    }

    // getters y setters
    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }
    public Integer getPageSizeOrDefault() { return pageSize == null ? 18 : pageSize; }

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public int getPageOrDefault() { return page == null ? 1 : page; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }

    public boolean getIsPrivate() { return isPrivate; }
    public void setIsPrivate(boolean isPrivate) { this.isPrivate = isPrivate; }

    public UUID getOwnedBy() { return ownedBy; }
    public void setOwnedBy(UUID ownedBy) { this.ownedBy = ownedBy;}

    public UUID getJoinedBy() { return joinedBy; }
    public void setJoinedBy(UUID joinedBy) { this.joinedBy = joinedBy;}

    public UUID getFriendsOf() { return friendsOf; }
    public void setFriendsOf(UUID friendsOf) { this.friendsOf = friendsOf;}

    public UUID getWithRequestsFrom() { return withRequestsFrom; }
    public void setWithRequestsFrom(UUID withRequestsFrom) { this.withRequestsFrom = withRequestsFrom;}

    public UUID getWithInvitationsTo(){
        return withInvitationsTo;
    }
    public void setWithInvitationsTo(UUID withInvitationsTo){
        this.withInvitationsTo = withInvitationsTo;
    }

    public Location getLocationEnum() {
        if (location == null || location.trim().isEmpty()) {
            return null;
        }
        return Location.fromDisplayName(location);
    }

    public Sports getSportsEnum(){
        if (sport == null || sport.trim().isEmpty()) {
            return null;
        }
        return Sports.valueOf(sport.toUpperCase());
    }
}