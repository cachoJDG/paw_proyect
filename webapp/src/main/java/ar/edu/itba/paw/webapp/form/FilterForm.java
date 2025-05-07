package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Min;

public class FilterForm {

    private String location;
    private String groupName;
    private String startDate;
    private String endDate;
    private Boolean myGroups;
    private Boolean joinedGroups;
    private Boolean isPrivate;
    private String sport;

    @Min(1)
    private Integer page;

    @Min(1)
    private Integer size;

    // al lado de page/size
    @Min(1) private Integer pageMy;
    @Min(1) private Integer sizeMy;
    @Min(1) private Integer pageJoined;
    @Min(1) private Integer sizeJoined;

    // getters y setters
    public Integer getPageMy()      { return pageMy; }
    public void    setPageMy(Integer p){ this.pageMy = p; }
    public Integer getSizeMy()      { return sizeMy; }
    public void    setSizeMy(Integer s){ this.sizeMy = s; }
    public Integer getPageJoined()      { return pageJoined; }
    public void    setPageJoined(Integer p){ this.pageJoined = p; }
    public Integer getSizeJoined()      { return sizeJoined; }
    public void    setSizeJoined(Integer s){ this.sizeJoined = s; }

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }

    public int getPageOrDefault() { return page == null ? 1 : page; }
    public int getSizeOrDefault() { return size == null ? 18 : size; }

    // métodos “orDefault”
    public int getPageMyOrDefault()     { return pageMy     == null ? 1  : pageMy; }
    public int getSizeMyOrDefault()     { return sizeMy     == null ? 18 : sizeMy; }
    public int getPageJoinedOrDefault() { return pageJoined == null ? 1  : pageJoined; }
    public int getSizeJoinedOrDefault() { return sizeJoined == null ? 18 : sizeJoined; }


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

}