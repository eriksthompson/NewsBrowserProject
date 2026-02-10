package com.erikthompson.newssearch.model;

import java.time.Instant;

public class Article {

    private final String title;
    private final String body;
    private final String source;
    private final Instant publishedAt;
    private final String url;

    public Article(String title, String body, String source,
                   Instant publishedAt, String url) {
        this.title = title;
        this.body = body;
        this.source = source;
        this.publishedAt = publishedAt;
        this.url = url;
    }

    public String getTitle() { return title; }
    public String getBody() { return body; }
    public String getSource() { return source; }
    public Instant getPublishedAt() { return publishedAt; }
    public String getUrl() { return url; }
}