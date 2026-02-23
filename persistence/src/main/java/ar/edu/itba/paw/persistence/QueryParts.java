package ar.edu.itba.paw.persistence;

import java.util.List;

public class QueryParts {
    String joins;
    String where;
    List<Object> parameters;

    public QueryParts(String joins, String where, List<Object> parameters) {
        this.joins = joins;
        this.where = where;
        this.parameters = parameters;
    }
}