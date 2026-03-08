package ar.edu.itba.paw.persistence.query;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserQueryParts implements QueryParts {

    private final String joins;
    private final String where;
    private final List<Object> parameters;



    public UserQueryParts(String firstName, String lastName, String mail, UUID userId, Long joinedInSessionId, UUID friendsWithUserId) {
        StringBuilder joins = new StringBuilder();
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        //build joins based on which fields are set
        if(joinedInSessionId != null) {
            joins.append(" join users_per_session on user_accounts.u_id = users_per_session.u_id ");
            where.append(" and users_per_session.s_id = ? ");
            params.add(joinedInSessionId);
        }
        if(friendsWithUserId != null) {
            joins.append(" join friendships on user_accounts.u_id = friendships.user_id ");
            where.append(" and friendships.friend_id = ? ");
            params.add(friendsWithUserId);
        }
        if(firstName != null) {
            where.append(" AND u.first_name = ? ");
            params.add(firstName);
        }
        if(lastName != null) {
            where.append(" AND u.last_name = ? ");
            params.add(lastName);
        }
        if(mail != null) {
            where.append(" AND u.mail = ? ");
            params.add(mail);
        }
        if(userId != null) {
            where.append(" AND u.id = ? ");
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
