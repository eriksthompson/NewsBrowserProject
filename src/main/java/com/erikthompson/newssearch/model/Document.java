package com.erikthompson.newssearch.model;
import java.time.Instant;
import java.util.Objects;

public class Document {

    private final String id;
    private final String title;
    private final String content;
    private final String source;
    private final Instant publishedAt;
    private final String url;

    public Document(String id,
                    String title,
                    String content,
                    String source,
                    Instant publishedAt,
                    String url) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.source = source;
        this.publishedAt = publishedAt;
        this.url = url;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getSource() {
        return source;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public String getUrl() {
        return url;
    }

    // Used for deduplication & indexing
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Document)) return false;
        Document document = (Document) o;
        return Objects.equals(id, document.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
