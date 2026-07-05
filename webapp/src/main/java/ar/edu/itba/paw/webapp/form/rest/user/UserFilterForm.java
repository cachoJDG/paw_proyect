package ar.edu.itba.paw.webapp.form.rest.user;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.QueryParam;
import java.util.UUID;

public class UserFilterForm {
    @QueryParam("firstName")
    private String firstName;

    @QueryParam("lastName")
    private String lastName;

    @QueryParam("mail")
    private String mail;

    @QueryParam("userId")
    private UUID userId;

    @QueryParam("joinedInSessionId")
    private Long joinedInSessionId;

    @QueryParam("joinedInEventId")
    private Long joinedInEventId;

    @QueryParam("friendsWithUserId")
    private UUID friendsWithUserId;

    @QueryParam("friendRequestSentByUserId")
    private UUID friendRequestSentByUserId;

    @QueryParam("friendRequestReceivedByUserId")
    private UUID friendRequestReceivedByUserId;

    @QueryParam("page")
    @DefaultValue("1")
    @Min(value = 1, message = "{filterForm.page.invalid}")
    private Integer page;

    @QueryParam("pageSize")
    @DefaultValue("18")
    @Min(value = 1, message = "{filterForm.pageSize.invalid.min}") @Max(value = 30, message = "{filterForm.pageSize.invalid.max}")
    private Integer pageSize;

    public UserFilterForm() {

    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Long getJoinedInSessionId() {
        return joinedInSessionId;
    }

    public void setJoinedInSessionId(Long joinedInSessionId) {
        this.joinedInSessionId = joinedInSessionId;
    }

    public UUID getFriendsWithUserId() {
        return friendsWithUserId;
    }

    public void setFriendsWithUserId(UUID friendsWithUserId) {
        this.friendsWithUserId = friendsWithUserId;
    }

    public UUID getFriendRequestSentByUserId() {
        return friendRequestSentByUserId;
    }

    public void setFriendRequestSentByUserId(UUID friendRequestSentByUserId) {
        this.friendRequestSentByUserId = friendRequestSentByUserId;
    }

    public UUID getFriendRequestReceivedByUserId() {
        return friendRequestReceivedByUserId;
    }

    public void setFriendRequestReceivedByUserId(UUID friendRequestReceivedByUserId) {
        this.friendRequestReceivedByUserId = friendRequestReceivedByUserId;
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

    public Integer getPageSizeOrDefault() { return pageSize == null ? 18 : pageSize; }

    public Long getJoinedInEventId() {
        return joinedInEventId;
    }

    public void setJoinedInEventId(Long joinedInEventId) {
        this.joinedInEventId = joinedInEventId;
    }


}
