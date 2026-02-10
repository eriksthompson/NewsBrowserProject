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

public class APParser implements ArticleParser {

    @Override
    public boolean supports(String url) {
        return url.contains("apnews.com");
    }
     private static final String SOURCE = "Associated Press";
    // Start with ONE category (expand later)
    private static final String CATEGORY_URL =
            "https://apnews.com/hub/us-news";

    // Safety limit (never crawl unlimited pages)
    private static final int MAX_ARTICLES = 10;

    @Override
    public List<Article> fetchArticles() {
        List<Article> articles = new ArrayList<>();

        try {
            Document doc = Jsoup.connect(CATEGORY_URL)
                    .userAgent("Mozilla/5.0")
                    .timeout(10_000)
                    .get();

            // AP article links contain "/article/"
            Elements links = doc.select("a[href^=/article/], a[href^=https://apnews.com/article/]");


            int count = 0;
            for (Element link : links) {
                if (count >= MAX_ARTICLES) break;

                String url = link.absUrl("href");
                if (url.isBlank()) continue;

                Article article = fetchArticle(url);
                if (article != null) {
                    articles.add(article);
                    count++;
                }
            }

        } catch (Exception e) {
            System.err.println("Failed to fetch AP articles");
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
            if (titleEl == null) return null;

            String title = titleEl.text();

            // Try multiple body selectors (AP changes often)
            Elements paragraphs =
                    doc.select("div.RichTextStoryBody p");

            if (paragraphs.isEmpty()) {
                paragraphs = doc.select("article p");
            }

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

            // Body (AP typically uses article tag)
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

            // Published time (best-effort)
            Instant publishedAt = extractPublishedTime(doc);

            return Optional.of(new Article(
                    title,
                    body,
                    "Associated Press",
                    publishedAt,
                    url
            ));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private Instant extractPublishedTime(Document doc) {
        try {
            Element timeEl = doc.selectFirst("time[datetime]");
            if (timeEl != null) {
                String datetime = timeEl.attr("datetime");
                return Instant.parse(datetime);
            }
        } catch (Exception ignored) {
        }
        return Instant.now(); // safe fallback
    }
}
