package com.erikthompson.newssearch.parser;

import java.util.List;
import java.util.Optional;

import org.jsoup.nodes.Document;

import com.erikthompson.newssearch.model.Article;

public interface ArticleParser {

    /**
     * Whether this parser can handle the given URL.
     */
    boolean supports(String url);

    /**
     * Parse an HTML document into an Article.
     *
     * @param document Parsed Jsoup document
     * @param url      Source URL
     * @return Optional Article if parsing succeeds
     */
    Optional<Article> parse(Document document, String url);

    
    List<Article> fetchArticles();

    String getSourceName();

}
