package ar.edu.itba.paw.persistence.query;

import javax.persistence.Query;
import java.util.List;


//TODO check abstract class?
public interface QueryParts {

    String getJoins();
    String getWhere();
    List<Object> getParameters();

    default void applyParameters(Query query, List<Object> params) {
        for (int i = 0; i < params.size(); i++) {
            query.setParameter(i + 1, params.get(i));
        }
    }
}
