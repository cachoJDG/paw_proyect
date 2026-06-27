package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.persistence.query.QueryParts;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SessionQueryParts implements QueryParts {

    private final String joins;
    private final String where;
    private final List<Object> parameters;

    public SessionQueryParts(String location, String groupName, String startDate, String endDate, UUID loggedUserId, UUID joinedBy, UUID ownedBy, UUID withRequestsFrom, UUID withInvitationsTo, boolean isPrivate, UUID friendsOf, String sport) {
        StringBuilder joins = new StringBuilder();
        StringBuilder where = new StringBuilder("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd")
                .withResolverStyle(ResolverStyle.STRICT);

        // 1. JOINS GENERALES
        if (startDate != null || endDate != null) {
            joins.append("LEFT JOIN event_sport es ON ss.s_id = es.s_id ");
        }

        if (joinedBy != null) {
            joins.append("JOIN users_per_session ups ON ss.s_id = ups.s_id AND ups.status = 'ACCEPTED' ");
        }

        if (withRequestsFrom != null) {
            joins.append("JOIN users_per_session ups_req ON ss.s_id = ups_req.s_id AND ups_req.status = 'PENDING' ");
        }

        if (withInvitationsTo != null) {
            joins.append("JOIN users_per_session ups_inv ON ss.s_id = ups_inv.s_id AND ups_inv.status = 'INVITED' ");
        }

        if (friendsOf != null && loggedUserId != null) {
            joins.append("JOIN users_per_session ups_friends ON ss.s_id = ups_friends.s_id AND ups_friends.status = 'ACCEPTED' ");
            joins.append("JOIN friendships f ON ups_friends.u_id = f.friend_id AND f.user_id = ? ");
            params.add(loggedUserId);
        }

        // 2. CONDICIONES WHERE
        if (location != null && !location.isEmpty()) {
            where.append("AND ss.location = ? ");
            params.add(location);
        }

        if (groupName != null && !groupName.isEmpty()) {
            String esc = groupName.replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");
            where.append("AND LOWER(ss.group_name) LIKE LOWER(?) ");
            params.add("%" + esc + "%");
        }

        if (startDate != null && !startDate.trim().isEmpty()) {
            LocalDate startLocal = LocalDate.parse(startDate.trim(), formatter);
            where.append("AND CAST(es.scheduled_at AS date) >= ? ");
            params.add(startLocal);
        }

        if (endDate != null && !endDate.trim().isEmpty()) {
            LocalDate endLocal = LocalDate.parse(endDate.trim(), formatter);
            where.append("AND CAST(es.scheduled_at AS date) <= ? ");
            params.add(endLocal);
        }

        if (sport != null) {
            where.append("AND ss.sport = ? ");
            params.add(sport);
        }

        if (ownedBy != null) {
            where.append("AND ss.creator_id = ? ");
            params.add(ownedBy);
        }

        if (joinedBy != null) {
            where.append("AND ups.u_id = ? ");
            params.add(joinedBy);
        }

        if (withRequestsFrom != null) {
            where.append("AND ups_req.u_id = ? ");
            params.add(withRequestsFrom);
        }

        if (withInvitationsTo != null) {
            where.append("AND ups_inv.u_id = ? ");
            params.add(withInvitationsTo);
        }

        if (isPrivate) {
            where.append("AND ss.is_private = ? ");
            params.add(true);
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

