package ar.edu.itba.paw.webapp.utils;

public class MIMETypes {

    private MIMETypes() {
        throw new AssertionError();
    }


    public static final String USER_TYPE = "application/vnd.sportrack.user.v1+json";
    public static final String USER_DETAILS_TYPE = "application/vnd.sportrack.userdetails.v1+json";
    public static final String USER_REGISTER_TYPE = "application/vnd.sportrack.userregister.v1+json";
    public static final String USER_GUEST_TYPE = "application/vnd.sportrack.userguest.v1+json";
    public static final String USER_GUEST_REGISTER_TYPE = "application/vnd.sportrack.userguestregister.v1+json";
    public static final String USER_PATCH_TYPE = "application/vnd.sportrack.userpatch.v1+json";
    public static final String USER_FORGOT_PASSWORD_TYPE = "application/vnd.sportrack.userforgotpassword.v1+json";
    public static final String USER_RESEND_VERIFICATION_TYPE = "application/vnd.sportrack.userresendverification.v1+json";
    public static final String USER_PASSWORD_CHANGE_TOKEN_TYPE = "application/vnd.sportrack.userpasswordchangetoken.v1+json";
    public static final String USER_PASSWORD_CHANGE_TYPE = "application/vnd.sportrack.userpasswordchange.v1+json";
    public static final String USER_FOOTBALL_STATS_TYPE = "application/vnd.sportrack.userfootballstats.v1+json";
    public static final String USER_TENNIS_STATS_TYPE = "application/vnd.sportrack.usertennisstats.v1+json";

    public static final String FRIENDS_SEND_REQUEST_TYPE = "application/vnd.sportrack.friendsendrequest.v1+json";
    public static final String FRIENDS_REQUEST_TYPE = "application/vnd.sportrack.friendrequest.v1+json";
    public static final String FRIENDS_ACCEPT_REQUEST_TYPE = "application/vnd.sportrack.friendacceptrequest.v1+json";

    public static final String SESSION_TYPE = "application/vnd.sportrack.session.v1+json";
    public static final String SESSION_DETAILS_TYPE = "application/vnd.sportrack.sessiondetails.v1+json";
    public static final String SESSION_CREATE_TYPE = "application/vnd.sportrack.sessioncreate.v1+json";
    public static final String SESSION_PARTICIPANT_TYPE = "application/vnd.sportrack.sessionparticipant.v1+json";
    public static final String SESSION_HANDLE_PARTICIPATION = "application/vnd.sportrack.sessionhandleparticipation.v1+json";
    public static final String SESSION_INVITE_TYPE = "application/vnd.sportrack.sessioninvite.v1+json";
    public static final String SESSION_JOIN_TYPE = "application/vnd.sportrack.sessionjoin.v1+json";
    public static final String SESSION_UPDATE_TYPE= "application/vnd.sportrack.sessionupdate.v1+json";
    public static final String SESSION_STATS_TYPE = "application/vnd.sportrack.sessionstats.v1+json";

    public static final String EVENT_TYPE = "application/vnd.sportrack.event.v1+json";
    public static final String EVENT_DETAILS_TYPE = "application/vnd.sportrack.eventdetails.v1+json";
    public static final String EVENT_CREATE_TYPE = "application/vnd.sportrack.eventcreate.v1+json";
    public static final String EVENT_ADD_PARTICIPANT_TYPE = "application/vnd.sportrack.addparticipant.v1+json";
    public static final String EVENT_STATS_TYPE = "application/vnd.sportrack.eventstats.v1+json";
    public static final String EVENT_UPDATE_TYPE = "application/vnd.sportrack.eventupdate.v1+json";

    public static final String UPLOAD_FOOTBALL_STATS_TYPE = "application/vnd.sportrack.uploadfootballstats.v1+json";
    public static final String UPLOAD_TENNIS_STATS_TYPE = "application/vnd.sportrack.uploadtennisstats.v1+json";

    public static final String EVENT_SET_TEAMS_TYPE = "application/vnd.sportrack.eventsetteams.v1+json";
    public static final String EVENT_TEAMS_TYPE = "application/vnd.sportrack.eventteams.v1+json";

    public static final String SESSION_PARTICIPANT_STATUS_TYPE = "application/vnd.sportrack.sessionparticipantstatus.v1+json";
    public static final String SESSION_SINGLE_PARTICIPANT_STATUS_TYPE = "application/vnd.sportrack.sessionsingleparticipantstatus.v1+json";

    public static final String SESSION_IMAGE_TYPE = "application/vnd.sportrack.sessionimage.v1+json";
    public static final String USER_IMAGE_TYPE = "application/vnd.sportrack.userimage.v1+json";

}
