package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Min;

public class FilterForm {

    private String location;
    private String groupName;
    private String startDate;
    private String endDate;
    private Boolean myGroups;
    private Boolean joinedGroups;

    @Min(1)
    private Integer page;

    @Min(1)
    private Integer size;

    // Getters y setters existentes...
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

    // Nuevo paginado
    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }

    public int getPageOrDefault() { return page == null ? 1 : page; }
    public int getSizeOrDefault() { return size == null ? 5 : size; }
}