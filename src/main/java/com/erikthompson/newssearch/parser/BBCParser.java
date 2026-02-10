package com.erikthompson.newssearch.parser;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import com.erikthompson.newssearch.model.Article;

public class BBCParser implements ArticleParser {

    @Override
    public boolean supports(String url) {
        return url.contains("bbc.com");
    }
      private static final String SOURCE = "BBC News";
    private static final String START_URL = "https://www.bbc.com/news";
    private static final int MAX_ARTICLES = 10;

    @Override
    public List<Article> fetchArticles() {
    List<Article> articles = new ArrayList<>();

    try {
        Document doc = Jsoup.connect(START_URL)
                .userAgent("Mozilla/5.0")
                .timeout(10_000)
                .get();

        Elements links = doc.select("a[href^=/news/]");

        int count = 0;
        for (Element link : links) {
            if (count >= MAX_ARTICLES) break;

            String url = link.absUrl("href");

            // ✅ MUST contain digits → real article
            if (!url.matches(".*/news/.*\\d+.*")) {
                continue;
            }

            // ❌ Skip live pages & video pages
            if (url.contains("/live") || url.contains("/av/")) {
                continue;
            }

            Article article = fetchArticle(url);
            if (article != null) {
                articles.add(article);
                count++;
            }
        }

    } catch (Exception e) {
        System.err.println("Failed to fetch BBC articles");
        e.printStackTrace();
    }

    return articles;
}
private Article fetchArticle(String url) {
    try {
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0")
                .timeout(10_000)
                .get();

        Element titleEl = doc.selectFirst("h1");
        Element articleEl = doc.selectFirst("article");

        if (titleEl == null || articleEl == null) {
            return null;
        }

        String title = titleEl.text();

        // ❌ Skip generic pages
        if (title.equalsIgnoreCase("news") ||
            title.equalsIgnoreCase("bbc news")) {
            return null;
        }

        Elements paragraphs = articleEl.select("p");
        StringBuilder body = new StringBuilder();

        for (Element p : paragraphs) {
            body.append(p.text()).append(" ");
        }

        if (body.length() < 150) {
            return null;
        }

        return new Article(
                title,
                body.toString().trim(),
                SOURCE,
                Instant.now(),
                url
        );

    } catch (Exception e) {
        return null;
    }
}


    @Override
    public String getSourceName() {
        return SOURCE;
    }

    @Override
    public Optional<Article> parse(Document doc, String url) {
        try {
            // Title
            Element titleEl = doc.selectFirst("h1");
            if (titleEl == null) {
                return Optional.empty();
            }
            String title = titleEl.text();

            // Main article container
            Element articleEl = doc.selectFirst("article");
            if (articleEl == null) {
                return Optional.empty();
            }

            // Paragraphs (BBC uses multiple content blocks)
            String body = articleEl.select("p")
                    .stream()
                    .map(Element::text)
                    .filter(text -> !text.isBlank())
                    .reduce("", (a, b) -> a + "\n" + b)
                    .trim();

            if (body.isEmpty()) {
                return Optional.empty();
            }

            Instant publishedAt = extractPublishedTime(doc);

            return Optional.of(new Article(
                    title,
                    body,
                    "BBC News",
                    publishedAt,
                    url
            ));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private Instant extractPublishedTime(Document doc) {
        try {
            // BBC usually includes a <time datetime="..."> tag
            Element timeEl = doc.selectFirst("time[datetime]");
            if (timeEl != null) {
                return Instant.parse(timeEl.attr("datetime"));
            }
        } catch (Exception ignored) {
        }
        return Instant.now(); // fallback if parsing fails
    }
}

