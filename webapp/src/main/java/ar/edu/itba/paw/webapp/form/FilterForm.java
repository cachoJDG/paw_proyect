package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.annotations.LocationConstraintForFilterForm;
import ar.edu.itba.paw.webapp.form.annotations.SportCheckForFilterForm;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

public class FilterForm {

    @LocationConstraintForFilterForm
    private String location;

    private String groupName;
    private String startDate;
    private String endDate;
    private Boolean myGroups;
    private Boolean joinedGroups;
    private Boolean isPrivate;

    @SportCheckForFilterForm
    private String sport;

    private Boolean withFriends;

    @Min(1) private Integer page;
    @Min(1) private Integer pageMy;
    @Min(1) private Integer pageJoined;

    @Min(1) @Max(30) private Integer pageSize;


    // getters y setters
    public Integer getPageMy()      { return pageMy; }
    public void    setPageMy(Integer p){ this.pageMy = p; }
    public Integer getPageJoined()      { return pageJoined; }
    public void    setPageJoined(Integer p){ this.pageJoined = p; }

    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }
    public Integer getPageSizeOrDefault() { return pageSize == null ? 18 : pageSize; }

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public int getPageOrDefault() { return page == null ? 1 : page; }

    // métodos “orDefault”
    public int getPageMyOrDefault()     { return pageMy     == null ? 1  : pageMy; }
    public int getPageJoinedOrDefault() { return pageJoined == null ? 1  : pageJoined; }


    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public Boolean getMyGroups() { return myGroups; }
    public void setMyGroups(Boolean myGroups) { this.myGroups = myGroups; }

    public Boolean getJoinedGroups() { return joinedGroups; }
    public void setJoinedGroups(Boolean joinedGroups) { this.joinedGroups = joinedGroups; }

    public Boolean getIsPrivate() { return isPrivate; }
    public void setIsPrivate(Boolean isPrivate) { this.isPrivate = isPrivate; }

    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }

    public Boolean getWithFriends() {return withFriends;}
    public void setWithFriends(Boolean withFriends) {this.withFriends = withFriends;}

}