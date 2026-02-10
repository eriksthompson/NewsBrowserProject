package com.erikthompson.newssearch;

import java.time.Instant;
import java.util.List;

import com.erikthompson.newssearch.crawler.Crawler;
import com.erikthompson.newssearch.index.Deduplicator;
import com.erikthompson.newssearch.index.Indexer;
import com.erikthompson.newssearch.index.InvertedIndex;
import com.erikthompson.newssearch.index.Tokenizer;
import com.erikthompson.newssearch.model.Article;
import com.erikthompson.newssearch.parser.APParser;
import com.erikthompson.newssearch.parser.ArticleParser;
import com.erikthompson.newssearch.parser.BBCParser;
import com.erikthompson.newssearch.parser.ReutersParser;
import com.erikthompson.newssearch.ranking.Ranker;
import com.erikthompson.newssearch.ranking.TfIdfRanker;
import com.erikthompson.newssearch.search.QueryParser;
import com.erikthompson.newssearch.search.SearchService;
import com.erikthompson.newssearch.cache.ArticleCache;
import com.erikthompson.newssearch.parser.CachedArticleParser;
import com.erikthompson.newssearch.ui.SearchApp;
import java.nio.file.Path;
import javafx.application.Application;

public class Main {

    public static void main(String[] args) {

        InvertedIndex index = new InvertedIndex();
        Tokenizer tokenizer = new Tokenizer();
        Deduplicator deduplicator = new Deduplicator();
        Indexer indexer = new Indexer(index, deduplicator, tokenizer);
        Article test = new Article(
            "AP Test Article",
            "Winning Numbers drawn",
            "Associated Press",
            Instant.now(),
            "https://apnews.com/article/winning-numbers-data-skrive-9a924b9315d54dc28f9574e545aaefbf"
        );

        indexer.index(test);
        Ranker ranker = new TfIdfRanker(index);
        SearchService searchService = new SearchService(index, ranker);
        QueryParser queryParser = new QueryParser(tokenizer);

        List<ArticleParser> parsers = List.of(
        new CachedArticleParser(
            new APParser(),
            Path.of("data/cache/ap.json")
        ),
        new CachedArticleParser(
            new BBCParser(),
            Path.of("data/cache/bbc.json")
        )
    // Reuters optional
);

        Crawler crawler = new Crawler(parsers, indexer);
        crawler.crawl();


        // ✅ Initialize shared context
        AppContext.init(searchService, queryParser);

        // ✅ Let JavaFX manage SearchApp lifecycle
        Application.launch(SearchApp.class, args);
    }
}
