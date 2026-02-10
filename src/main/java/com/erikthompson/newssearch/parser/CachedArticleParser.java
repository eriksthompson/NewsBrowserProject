package com.erikthompson.newssearch.parser;

import com.erikthompson.newssearch.cache.ArticleCache;
import com.erikthompson.newssearch.model.Article;
import org.jsoup.nodes.Document;

import java.util.Optional;
import java.nio.file.Path;
import java.util.List;

public class CachedArticleParser implements ArticleParser {

    private final ArticleParser delegate;
    private final Path cachePath;

    public CachedArticleParser(ArticleParser delegate, Path cachePath) {
        this.delegate = delegate;
        this.cachePath = cachePath;
    }

    @Override
    public List<Article> fetchArticles() {

        // 1️⃣ Try cache first
        List<Article> cached = ArticleCache.load(cachePath);
        if (!cached.isEmpty()) {
            System.out.println(
                "Loaded " + cached.size() +
                " cached articles from " + delegate.getSourceName()
            );
            return cached;
        }

        // 2️⃣ Otherwise crawl and cache
        List<Article> fresh = delegate.fetchArticles();
        ArticleCache.save(cachePath, fresh);

        return fresh;
    }

    // 🔁 Delegate everything else

    @Override
    public boolean supports(String url) {
        return delegate.supports(url);
    }

    @Override
    public Optional<Article> parse(Document doc, String url) {
        return delegate.parse(doc, url);
    }

    @Override
    public String getSourceName() {
        return delegate.getSourceName();
    }
}
