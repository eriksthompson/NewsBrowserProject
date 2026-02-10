package com.erikthompson.newssearch.model;
import java.util.Objects;

public class SearchResult {

    private final Document document;
    private final double score;

    public SearchResult(Document document, double score) {
        this.document = document;
        this.score = score;
    }

    public Document getDocument() {
        return document;
    }

    public double getScore() {
        return score;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SearchResult)) return false;
        SearchResult that = (SearchResult) o;
        return Double.compare(that.score, score) == 0
                && Objects.equals(document, that.document);
    }

    @Override
    public int hashCode() {
        return Objects.hash(document, score);
    }

    @Override
    public String toString() {
        return "SearchResult{" +
                "title='" + document.getTitle() + '\'' +
                ", score=" + score +
                '}';
    }
}
