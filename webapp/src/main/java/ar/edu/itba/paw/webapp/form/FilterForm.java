package ar.edu.itba.paw.webapp.form;

public class FilterForm {
    private String location;
    private String groupName;
    private String startDate;
    private String endDate;
    private Boolean myGroups;
    private Boolean joinedGroups;

    // Getters y setters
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
}