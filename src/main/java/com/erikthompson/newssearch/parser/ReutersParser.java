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

public class ReutersParser implements ArticleParser {

    @Override
    public boolean supports(String url) {
        return url.contains("reuters.com");
    }

    private static final String SOURCE = "Reuters";
    private static final String RSS_URL =
            "https://feeds.reuters.com/reuters/worldNews";

    private static final int MAX_ARTICLES = 10;

    @Override
    public List<Article> fetchArticles() {
        List<Article> articles = new ArrayList<>();

        try {
            Document rss = Jsoup.connect(RSS_URL)
                    .timeout(10_000)
                    .get();

            Elements items = rss.select("item");

            int count = 0;
            for (Element item : items) {
                if (count >= MAX_ARTICLES) break;

                String title = item.selectFirst("title").text();
                String link = item.selectFirst("link").text();
                String description = item.selectFirst("description").text();

                Article article = new Article(
                        title,
                        description,
                        SOURCE,
                        Instant.now(),
                        link
                );

                articles.add(article);
                count++;
            }

        } catch (Exception e) {
            System.err.println("Failed to fetch Reuters RSS");
            e.printStackTrace();
        }

        return articles;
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

            // Main article body (Reuters commonly uses <article>)
            Element articleEl = doc.selectFirst("article");
            if (articleEl == null) {
                return Optional.empty();
            }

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
                    "Reuters",
                    publishedAt,
                    url
            ));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private Instant extractPublishedTime(Document doc) {
        try {
            // Reuters usually includes a <time datetime="..."> element
            Element timeEl = doc.selectFirst("time[datetime]");
            if (timeEl != null) {
                return Instant.parse(timeEl.attr("datetime"));
            }
        } catch (Exception ignored) {
        }
        return Instant.now(); // safe fallback
    }
}

