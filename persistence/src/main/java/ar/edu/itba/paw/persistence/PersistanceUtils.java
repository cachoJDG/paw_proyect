package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Session;
import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.UUID;

public class PersistanceUtils {

    public static final RowMapper<User> USER_MAPPER = (rs, rowNum) ->
            new User(
                    rs.getString("mail"),
                    rs.getObject("u_id", UUID.class),
                    rs.getString("password"),
                    rs.getString("firstname"),
                    rs.getString("lastname"),
                    rs.getDate("birthdate"),
                    rs.getString("gender"),
                    rs.getString("u_language"),
                    rs.getObject("image_id", UUID.class)
            );

    public static final RowMapper<Session> SESSION_MAPPER = (rs, rowNum) ->
            new Session(
                    rs.getObject("creator_id", UUID.class),
                    rs.getString("description"),
                    rs.getString("location"),
                    Sports.valueOf(rs.getString("sport")),
                    rs.getObject("s_id", UUID.class),
                    rs.getDate("date_created").toLocalDate(),
                    rs.getShort("max_participants")
            );
}
