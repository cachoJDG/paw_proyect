package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.annotations.LocationConstraintForFilterForm;
import ar.edu.itba.paw.webapp.form.annotations.SportCheckForFilterForm;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.QueryParam;

public class FilterForm {

    @QueryParam("location")
    @LocationConstraintForFilterForm
    private String location;

    @QueryParam("groupName")
    private String groupName;

    //TODO: Usar LocalDateTime y hacer un validator custom que verifique el formato
    @QueryParam("startDate")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Formato debe ser YYYY-MM-DD")
    private String startDate;

    @QueryParam("endDate")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$")
    private String endDate;

    @QueryParam("myGroups")
    @DefaultValue("false")
    private boolean myGroups;

    @QueryParam("joinedGroups")
    @DefaultValue("false")
    private boolean joinedGroups;

    @QueryParam("isPrivate")
    @DefaultValue("false")
    private boolean isPrivate;

    @QueryParam("sport")
    @SportCheckForFilterForm
    private String sport;

    @QueryParam("withFriends")
    @DefaultValue("false")
    private boolean withFriends;

    // Paginación estándar
    @QueryParam("page")
    @DefaultValue("1")
    @Min(1)
    private Integer page;

    @QueryParam("pageMy")
    @DefaultValue("1")
    @Min(1)
    private Integer pageMy;

    @QueryParam("pageJoined")
    @DefaultValue("1")
    @Min(1)
    private Integer pageJoined;

    @QueryParam("pageSize")
    @DefaultValue("18")
    @Min(1) @Max(30)
    private Integer pageSize;

    public FilterForm() {

    }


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

    public boolean getMyGroups() { return myGroups; }
    public void setMyGroups(boolean myGroups) { this.myGroups = myGroups; }

    public boolean getJoinedGroups() { return joinedGroups; }
    public void setJoinedGroups(boolean joinedGroups) { this.joinedGroups = joinedGroups; }

    public boolean getIsPrivate() { return isPrivate; }
    public void setIsPrivate(boolean isPrivate) { this.isPrivate = isPrivate; }

    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }

    public boolean getWithFriends() {return withFriends;}
    public void setWithFriends(boolean withFriends) {this.withFriends = withFriends;}

}