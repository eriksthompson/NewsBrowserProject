package com.erikthompson.newssearch.crawler;

import java.util.List;

import com.erikthompson.newssearch.index.Indexer;
import com.erikthompson.newssearch.model.Article;
import com.erikthompson.newssearch.parser.ArticleParser;

public class Crawler {

    private final List<ArticleParser> parsers;
    private final Indexer indexer;

    public Crawler(List<ArticleParser> parsers, Indexer indexer) {
        this.parsers = parsers;
        this.indexer = indexer;
    }

    /**
     * Crawl all configured sources and index their articles.
     */
    public void crawl() {
        for (ArticleParser parser : parsers) {
            crawlSource(parser);
        }
    }

    private void crawlSource(ArticleParser parser) {
        try {
            List<Article> articles = parser.fetchArticles();

            for (Article article : articles) {
                indexer.index(article);
            }

            System.out.println(
                "Indexed " + articles.size() +
                " articles from " + parser.getSourceName()
            );

        } catch (Exception e) {
            System.err.println(
                "Failed to crawl source: " + parser.getSourceName()
            );
            e.printStackTrace();
        }
    }
}
