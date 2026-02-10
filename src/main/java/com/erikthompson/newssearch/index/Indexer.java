package com.erikthompson.newssearch.index;

import java.util.List;
import java.util.UUID;

import com.erikthompson.newssearch.model.Article;
import com.erikthompson.newssearch.model.Document;

public class Indexer {

    private final InvertedIndex invertedIndex;
    private final Deduplicator deduplicator;
    private final Tokenizer tokenizer;

    public Indexer(InvertedIndex invertedIndex,
                   Deduplicator deduplicator,
                   Tokenizer tokenizer) {
        this.invertedIndex = invertedIndex;
        this.deduplicator = deduplicator;
        this.tokenizer = tokenizer;
    }

    /**
     * Index a parsed article.
     */
    public void index(Article article) {
        Document document = toDocument(article);

        if (deduplicator.isDuplicate(document)) {
            return; // skip duplicates
        }

        List<String> tokens = tokenizer.tokenize(document.getContent());

        System.out.println("INDEXING TOKENS: " + tokens);

        invertedIndex.add(document, tokens);
    }

    /**
     * Convert Article → Document (searchable unit).
     */
    private Document toDocument(Article article) {
        return new Document(
                UUID.randomUUID().toString(),
                article.getTitle(),
                article.getTitle() + "\n" + article.getBody(),
                article.getSource(),
                article.getPublishedAt(),
                article.getUrl()
        );
    }
}
