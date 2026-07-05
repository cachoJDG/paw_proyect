package ar.edu.itba.paw.webapp.form.rest.user;

import ar.edu.itba.paw.models.friends.FriendshipStatus;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.QueryParam;
import java.util.UUID;

public class FriendRequestFilterForm {
    @QueryParam("sentBy")
    private UUID sentBy;

    @QueryParam("sentTo")
    private UUID sentTo;

    @QueryParam("sentByMail")
    private String sentByMail;

    @QueryParam("sentToMail")
    private String sentToMail;

    @QueryParam("page")
    @DefaultValue("1")
    @Min(value = 1, message = "{filterForm.page.invalid}")
    private Integer page;

    @QueryParam("pageSize")
    @DefaultValue("18")
    @Min(value = 1, message = "{filterForm.pageSize.invalid.min}") @Max(value = 30, message = "{filterForm.pageSize.invalid.max}")
    private Integer pageSize;

    @QueryParam("status")
    private FriendshipStatus status;

    @QueryParam("id")
    private Long id;



    public FriendRequestFilterForm() {
    }

    public UUID getSentBy() {
        return sentBy;
    }

    public void setSentBy(UUID sentBy) {
        this.sentBy = sentBy;
    }

    public UUID getSentTo() {
        return sentTo;
    }

    public void setSentTo(UUID sentTo) {
        this.sentTo = sentTo;
    }

    public String getSentByMail() {
        return sentByMail;
    }

    public void setSentByMail(String sentByMail) {
        this.sentByMail = sentByMail;
    }

    public String getSentToMail() {
        return sentToMail;
    }

    public void setSentToMail(String sentToMail) {
        this.sentToMail = sentToMail;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public FriendshipStatus getStatus() {
        return status;
    }

    public void setStatus(FriendshipStatus status) {
        this.status = status;
    }
}
