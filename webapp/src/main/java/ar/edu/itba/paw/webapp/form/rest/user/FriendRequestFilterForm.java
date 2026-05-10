package ar.edu.itba.paw.webapp.form.rest.user;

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
    @Min(1)
    private Integer page;

    @QueryParam("pageSize")
    @DefaultValue("18")
    @Min(1) @Max(30)
    private Integer pageSize;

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

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}
