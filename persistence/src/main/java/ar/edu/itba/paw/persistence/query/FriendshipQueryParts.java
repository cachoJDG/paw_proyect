package ar.edu.itba.paw.persistence.query;

import ar.edu.itba.paw.models.friends.FriendshipStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FriendshipQueryParts implements QueryParts{

    private final String where;
    private final String joins;
    private final List<Object> parameters;

    public FriendshipQueryParts(FriendshipStatus status,
                                Long friendshipId,
                                UUID sentBy,
                                UUID sentTo,
                                String sentByMail,
                                String sentToMail)
    {
        String joins = "";
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if(friendshipId != null){
            where.append(" AND id = ? ");
            params.add(friendshipId);
        }

        if(sentBy != null){
            where.append(" AND user_id = ? ");
            params.add(sentBy);
        }
        if(sentTo != null){
            where.append(" AND friend_id = ? ");
            params.add(sentTo);
        }
        if(sentByMail != null){
            where.append(" AND exists(select 1 from user_accounts u" +
                    " where u.u_id = f.user_id and u.mail = ?) ");
            params.add(sentByMail);
        }
        if(sentToMail != null){
            where.append(" AND exists(select 1 from user_accounts u2" +
                    " where u2.u_id = f.friend_id and u2.mail = ?) ");
            params.add(sentToMail);
        }
        if(status != null) {
            where.append(" AND f.status = ? ");
            params.add(status.name());
        }
        this.joins = joins;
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
