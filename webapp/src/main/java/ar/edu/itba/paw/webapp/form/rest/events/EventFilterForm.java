package ar.edu.itba.paw.webapp.form.rest.events;

import ar.edu.itba.paw.webapp.form.annotations.ValidDate;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.QueryParam;
import java.util.UUID;

public class EventFilterForm {

    @QueryParam("eventId")
    private Long eventId;

    @QueryParam("sessionId")
    private Long sessionId;

    @QueryParam("joinedBy")
    private UUID joinedBy;


    @QueryParam("startDate")
    @ValidDate
    private String startDate;

    @QueryParam("endDate")
    @ValidDate
    private String endDate;

    @QueryParam("finished")
    private Boolean finished;

    @QueryParam("page")
    @DefaultValue("1")
    @Min(value = 1, message = "{filterForm.page.invalid}")
    private Integer page;

    @QueryParam("pageSize")
    @DefaultValue("18")
    @Min(value = 1, message = "{filterForm.pageSize.invalid.min}") @Max(value = 30, message = "{filterForm.pageSize.invalid.max}")
    private Integer pageSize;


    public EventFilterForm() {

    }


    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public UUID getJoinedBy() {
        return joinedBy;
    }

    public void setJoinedBy(UUID joinedBy) {
        this.joinedBy = joinedBy;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public Boolean getFinished() {
        return finished;
    }

    public void setFinished(Boolean finished) {
        this.finished = finished;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}
