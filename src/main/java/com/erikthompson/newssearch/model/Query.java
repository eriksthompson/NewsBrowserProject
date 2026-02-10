package com.erikthompson.newssearch.model;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Query {

    private final String rawQuery;
    private final List<String> terms;

    public Query(String rawQuery, List<String> terms) {
        this.rawQuery = rawQuery;
        this.terms = List.copyOf(terms);
    }

    public String getRawQuery() {
        return rawQuery;
    }

    public List<String> getTerms() {
        return Collections.unmodifiableList(terms);
    }

    public boolean isEmpty() {
        return terms.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Query)) return false;
        Query query = (Query) o;
        return Objects.equals(rawQuery, query.rawQuery)
                && Objects.equals(terms, query.terms);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rawQuery, terms);
    }

    @Override
    public String toString() {
        return "Query{" +
                "rawQuery='" + rawQuery + '\'' +
                ", terms=" + terms +
                '}';
    }
}
