package ar.edu.itba.paw.persistence.query;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserQueryParts implements QueryParts {

    private final String joins;
    private final String where;
    private final List<Object> parameters;



    public UserQueryParts(String firstName,
                          String lastName, String mail, UUID userId, Long joinedInSessionId,
                          UUID friendsWithUserId,
                          UUID friendRequestSentByUserId,
                          UUID friendRequestReceivedByUserId,
                          Long eventId) {
        StringBuilder joins = new StringBuilder();
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();


        if(joinedInSessionId != null) {
            joins.append(" join users_per_session on user_accounts.u_id = users_per_session.u_id ");
            where.append(" and users_per_session.s_id = ? and users_per_session.status = 'ACCEPTED' ");
            params.add(joinedInSessionId);
        }

        if(friendsWithUserId != null || friendRequestSentByUserId != null || friendRequestReceivedByUserId != null) {
            joins.append(" join friendships on user_accounts.u_id = friendships.user_id ");
        }

        if(friendsWithUserId != null) {
            where.append(" and friendships.friend_id = ? and friendships.status = 'ACCEPTED'");
            params.add(friendsWithUserId);
        }
        if(friendRequestSentByUserId != null) {
            where.append(" and friendships.user_id = ? and friendships.status = 'PENDING'");
            params.add(friendRequestSentByUserId);
        }
        if(friendRequestReceivedByUserId != null) {
            where.append(" and friendships.friend_id = ? and friendships.status = 'PENDING'");
            params.add(friendRequestReceivedByUserId);
        }

        if(eventId != null) {
            where.append(" exists(select 1 from event_tennis_stats ets where user_accounts.u_id = ets.u_id and ets.ev_id = ?) or exists(select 1 from event_futbol_stats efs where user_accounts.u_id = efs.u_id and efs.ev_id = ?) ");
            params.add(eventId);
            params.add(eventId);
        }

        if(firstName != null) {
            where.append(" AND user_accounts.first_name = ? ");
            params.add(firstName);
        }
        if(lastName != null) {
            where.append(" AND user_accounts.last_name = ? ");
            params.add(lastName);
        }
        if(mail != null) {
            where.append(" AND user_accounts.mail = ? ");
            params.add(mail);
        }
        if(userId != null) {
            where.append(" AND user_accounts.u_id = ? ");
            params.add(userId);
        }
        this.joins = joins.toString();
        this.where = where.toString();
        this.parameters = params;
    }

    @Override
    public String getJoins() {
        return joins;
    }

    @Override
    public String getWhere() {
        return where;
    }

    @Override
    public List<Object> getParameters() {
        return parameters;
    }

}
